package server;

import network.Constants;
import network.Message;
import rmi.ScoreService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class GameServer {

    private static final class ScoreResult {
        final int score;
        final String rank;
        final String info;
        final String leaderboard;

        ScoreResult(int score, String rank, String info, String leaderboard) {
            this.score = score;
            this.rank = rank;
            this.info = info;
            this.leaderboard = leaderboard;
        }
    }

    private final int port;
    private final String rmiHost;
    private final GameState state = new GameState();
    private final ClientHandler[] handlers = new ClientHandler[Constants.PLAYER_COUNT];
    private final ExecutorService rmiPool = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "rmi-call");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean running;
    private ServerSocket serverSocket;

    public GameServer(int port, String rmiHost) {
        this.port = port;
        this.rmiHost = rmiHost;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        log("TCP game server listening on port " + port);
        log("RMI ScoreService expected at " + rmiHost + ":" + Constants.RMI_PORT);

        Thread accept = new Thread(this::acceptLoop, "accept");
        accept.start();
        Thread loop = new Thread(this::gameLoop, "game-loop");
        loop.start();
    }

    public void stop() {
        running = false;
        try {
            serverSocket.close();
        } catch (IOException ignored) {
        }

        ClientHandler[] copy;
        synchronized (this) {
            copy = handlers.clone();
        }

        for (ClientHandler h : copy) {
            if (h != null) {
                h.close();
            }
        }

        rmiPool.shutdownNow();
    }

    private void acceptLoop() {
        int counter = 0;

        while (running) {
            try {
                Socket socket = serverSocket.accept();
                socket.setTcpNoDelay(true);
                log("[TCP] New connection from " + socket.getRemoteSocketAddress());
                new Thread(new ClientHandler(socket, this), "client-" + (++counter)).start();
            } catch (IOException e) {
                if (running) {
                    log("[TCP] accept() failed: " + e.getMessage());
                }
            }
        }
    }

    synchronized int register(ClientHandler handler, String requestedName, int requestedRole) {
        if (requestedRole >= 0 && requestedRole < handlers.length) {
            if (handlers[requestedRole] != null) {
                log("[TCP] Connection refused: " + Constants.ROLE_NAMES[requestedRole] + " is already connected");
                return -2;
            }
            return registerAt(handler, requestedName, requestedRole);
        }

        for (int slot = 0; slot < handlers.length; slot++) {
            if (handlers[slot] == null) {
                return registerAt(handler, requestedName, slot);
            }
        }

        log("[TCP] Connection refused: server is full");
        return -1;
    }

    private int registerAt(ClientHandler handler, String requestedName, int slot) {
        handlers[slot] = handler;
        String name = requestedName == null || requestedName.trim().isEmpty()
                ? Constants.ROLE_NAMES[slot] : requestedName.trim();
        state.setConnected(slot, true, name);
        log("[TCP] " + name + " joined as " + Constants.ROLE_NAMES[slot]);
        return slot;
    }

    synchronized void unregister(ClientHandler handler) {
        for (int slot = 0; slot < handlers.length; slot++) {
            if (handlers[slot] == handler) {
                handlers[slot] = null;
                state.setConnected(slot, false, Constants.ROLE_NAMES[slot]);
                log("[TCP] " + Constants.ROLE_NAMES[slot] + " disconnected");
            }
        }
    }

    String playerName(int slot) {
        return state.snapshot().players[slot].name;
    }

    void handleMessage(int slot, Message m) {
        switch (m.type) {
            case MOVE_LEFT:
            case MOVE_RIGHT:
            case JUMP:
                state.handleInput(slot, m.type, m.pressed);
                break;
            case RESTART:
                state.requestRestart();
                break;
            default:
                break;
        }
    }

    private void gameLoop() {
        long next = System.nanoTime();

        while (running) {
            state.update();

            GameState.ScoreRequest request = state.pollScoreRequest();
            if (request != null) {
                callScoreService(request);
            }

            broadcast(state.snapshot());

            next += Constants.FRAME_NANOS;
            long sleepNanos = next - System.nanoTime();

            if (sleepNanos > 0) {
                try {
                    Thread.sleep(sleepNanos / 1_000_000L, (int) (sleepNanos % 1_000_000L));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            } else {
                next = System.nanoTime();
            }
        }
    }

    private void broadcast(Message m) {
        ClientHandler[] copy;

        synchronized (this) {
            copy = handlers.clone();
        }

        for (ClientHandler h : copy) {
            if (h != null) {
                h.send(m);
            }
        }
    }

    private void callScoreService(final GameState.ScoreRequest r) {
        final Callable<ScoreResult> task = () -> fetchScore(r);
        final Future<ScoreResult> future = rmiPool.submit(task);

        rmiPool.execute(() -> {
            ScoreResult result;

            try {
                result = future.get(Constants.RMI_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                future.cancel(true);
                log("[RMI] ERROR: no answer after " + Constants.RMI_TIMEOUT_MS + " ms");
                result = new ScoreResult(0, "N/A", "RMI service did not answer (" + rmiHost + ")", "");
            } catch (Exception e) {
                log("[RMI] ERROR: " + e);
                result = new ScoreResult(0, "N/A", "RMI service unreachable (" + rmiHost + ")", "");
            }

            state.setScoreResult(r.gameId, result.score, result.rank, result.info, result.leaderboard);
        });
    }

    private ScoreResult fetchScore(GameState.ScoreRequest r) throws Exception {
        log("[RMI] Level finished. Looking up '" + Constants.RMI_SERVICE_NAME
                + "' on " + rmiHost + ":" + Constants.RMI_PORT);

        Registry registry = LocateRegistry.getRegistry(rmiHost, Constants.RMI_PORT);
        ScoreService service = (ScoreService) registry.lookup(Constants.RMI_SERVICE_NAME);

        boolean valid = service.validateLevelCompletion(Constants.LEVEL_ID,
                r.elapsedMillis, r.gems, r.totalGems, r.deaths);

        if (!valid) {
            log("[RMI] Completion REJECTED by the service");
            return new ScoreResult(0, "INVALID", "Completion rejected by the RMI service", "");
        }

        int score = service.calculateScore(r.elapsedMillis, r.gems, r.deaths);
        String rank = service.getRank(score);
        String host = service.getServiceHost();

        log("[RMI] Score = " + score + " (" + rank + ") computed on " + host);

        String board = "";

        try {
            service.submitScore(r.teamName, score, rank);
            board = String.join("\n", service.getTopScores(Constants.LEADERBOARD_SIZE));
        } catch (RemoteException e) {
            log("[RMI] Leaderboard unavailable: " + e.getMessage());
        }

        return new ScoreResult(score, rank, "Score computed remotely by RMI service on " + host, board);
    }

    private static void log(String text) {
        System.out.println("[SERVER] " + text);
    }
}
