package network;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;


public class ClientConnection {


    public interface Listener {
        void onState(Message state);

        void onConnectionLost(String reason);
    }

    public static final class Welcome {
        public final int role;
        public final String name;

        Welcome(int role, String name) {
            this.role = role;
            this.name = name;
        }
    }

    private final Listener listener;

    private volatile Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private volatile boolean connected;
    private final Object sendLock = new Object();

    public ClientConnection(Listener listener) {
        this.listener = listener;
    }

    public boolean isConnected() {
        return connected;
    }

    public Welcome connect(String host, int port, String name) throws IOException {
        return connect(host, port, name, -1);
    }

    public Welcome connect(String host, int port, String name, int requestedRole) throws IOException {
        Socket s = new Socket();
        try {
            s.connect(new InetSocketAddress(host, port), Constants.CONNECT_TIMEOUT_MS);
            s.setTcpNoDelay(true);
            s.setSoTimeout(Constants.HANDSHAKE_TIMEOUT_MS);


            ObjectOutputStream o = new ObjectOutputStream(s.getOutputStream());
            o.flush();
            ObjectInputStream i = new SafeObjectInputStream(s.getInputStream());

            o.writeUnshared(Message.hello(name, requestedRole));
            o.reset();
            o.flush();

            Message reply = readMessage(i);
            if (reply != null && reply.type == Message.Type.FULL) {
                throw new IOException("The server already has two players.");
            }
            if (reply != null && reply.type == Message.Type.ROLE_TAKEN) {
                throw new IOException("The requested role is already connected.");
            }
            if (reply == null || reply.type != Message.Type.WELCOME) {
                throw new IOException("Unexpected answer from the server.");
            }
            s.setSoTimeout(Constants.READ_TIMEOUT_MS);

            out = o;
            in = i;
            socket = s;
            connected = true;
            return new Welcome(reply.role, reply.text);
        } catch (IOException | RuntimeException e) {
            closeQuietly(s);
            throw e;
        }
    }


    public void start() {
        final Socket mine = socket;
        final ObjectInputStream myIn = in;
        if (mine == null || myIn == null) {
            return;
        }
        Thread receiver = new Thread(() -> receiveLoop(mine, myIn), "receiver");
        receiver.setDaemon(true);
        receiver.start();

        Thread pinger = new Thread(() -> pingLoop(mine), "ping");
        pinger.setDaemon(true);
        pinger.start();
    }

    public void send(Message m) {
        if (!connected) {
            return;
        }
        try {
            synchronized (sendLock) {
                out.writeUnshared(m);
                out.reset();
                out.flush();
            }
        } catch (IOException e) {
            if (connected) {
                connected = false;
                closeQuietly(socket);
                listener.onConnectionLost("Could not send to the server: " + e.getMessage());
            }
        }
    }

    public void close() {
        connected = false;
        Socket s = socket;
        socket = null;
        closeQuietly(s);
    }


    private void receiveLoop(Socket mine, ObjectInputStream myIn) {
        try {
            while (connected && socket == mine) {
                Message m = readMessage(myIn);
                if (m != null && m.type == Message.Type.STATE) {
                    listener.onState(m);
                }
            }
        } catch (SocketTimeoutException e) {
            lost(mine, "The server stopped responding (timeout).");
        } catch (IOException e) {
            lost(mine, "The connection to the server was closed.");
        }
    }
    private void pingLoop(Socket mine) {
        try {
            while (connected && socket == mine) {
                Thread.sleep(Constants.PING_INTERVAL_MS);
                send(Message.ping());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void lost(Socket mine, String reason) {
        if (connected && socket == mine) {
            connected = false;
            closeQuietly(mine);
            listener.onConnectionLost(reason);
        }
    }


    private static Message readMessage(ObjectInputStream i) throws IOException {
        try {
            return (Message) i.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Invalid data received from the server", e);
        }
    }

    private static void closeQuietly(Socket s) {
        if (s == null) {
            return;
        }
        try {
            s.close();
        } catch (IOException ignored) {
        }
    }
}
