package server;

import network.Constants;
import network.Message;
import network.SafeObjectInputStream;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final GameServer server;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private volatile int slot = -1;

    private final BlockingQueue<Message> outbox = new ArrayBlockingQueue<>(1);
    private volatile Thread writer;

    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    public int getSlot() {
        return slot;
    }

    @Override
    public void run() {
        String who = socket.getRemoteSocketAddress().toString();

        try {
            socket.setSoTimeout(Constants.HANDSHAKE_TIMEOUT_MS);

            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new SafeObjectInputStream(socket.getInputStream());

            Message hello = (Message) in.readObject();

            if (hello == null || hello.type != Message.Type.HELLO) {
                return;
            }

            int assigned = server.register(this, cleanName(hello.text), hello.role);

            if (assigned < 0) {
                write(assigned == -2 ? Message.roleTaken(hello.role) : Message.full());
                return;
            }

            slot = assigned;
            write(Message.welcome(slot, server.playerName(slot)));

            socket.setSoTimeout(Constants.READ_TIMEOUT_MS);

            Thread w = new Thread(this::writerLoop, "writer-" + slot);
            w.setDaemon(true);
            writer = w;
            w.start();

            while (!socket.isClosed()) {
                Message m = (Message) in.readObject();

                if (m == null || m.type == null) {
                    continue;
                }

                server.handleMessage(slot, m);
            }

        } catch (EOFException | SocketException e) {
        } catch (SocketTimeoutException e) {
            System.out.println("[TCP] Timeout: nothing received from " + who);
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("[TCP] Error with " + who + ": " + e.getMessage());
        } finally {
            close();

            if (slot >= 0) {
                server.unregister(this);
            }
        }
    }

    public void send(Message m) {
        outbox.clear();
        outbox.offer(m);
    }

    private void writerLoop() {
        try {
            while (!socket.isClosed()) {
                write(outbox.take());
            }
        } catch (InterruptedException e) {
        } catch (IOException e) {
            close();
        }
    }

    private void write(Message m) throws IOException {
        out.writeUnshared(m);
        out.reset();
        out.flush();
    }

    public void close() {
        Thread w = writer;

        if (w != null) {
            w.interrupt();
        }

        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    private static String cleanName(String raw) {
        if (raw == null) {
            return "";
        }

        String s = raw.replaceAll("\\p{Cntrl}", "").trim();

        return s.length() > Constants.MAX_NAME_LENGTH
                ? s.substring(0, Constants.MAX_NAME_LENGTH)
                : s;
    }
}
