package client;

import game.LevelMap;
import network.ClientConnection;
import network.Constants;
import network.Message;
import network.PlayerState;
import server.MainServer;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicBoolean;

public class GamePanel extends JPanel {
    private static final Color FIRE_COLOR = new Color(255, 80, 80);
    private static final Color WATER_COLOR = new Color(80, 150, 255);

    private final LevelMap map = new LevelMap();
    private final String host;
    private final String playerName;
    private final int requestedRole;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final AtomicBoolean leftPressed = new AtomicBoolean();
    private final AtomicBoolean rightPressed = new AtomicBoolean();
    private final AtomicBoolean jumpPressed = new AtomicBoolean();
    private volatile ClientConnection connection;
    private volatile Message state = Message.state();
    private volatile int role = -1;
    private volatile String connectionStatus = "Connexion au serveur…";

    public GamePanel(String host, String playerName, int requestedRole) {
        this.host = host;
        this.playerName = playerName;
        this.requestedRole = requestedRole;
        setPreferredSize(new Dimension(map.cols() * LevelMap.TILE,
                map.rows() * LevelMap.TILE + 58));
        setBackground(new Color(40, 44, 58));
        setFocusable(true);
        installControls();

        new Timer(33, event -> repaint()).start();
        Thread reconnect = new Thread(this::connectionLoop, "duoquest-connection");
        reconnect.setDaemon(true);
        reconnect.start();
    }

    private void installControls() {
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent event) { handleKey(event, true); }
            @Override public void keyReleased(KeyEvent event) { handleKey(event, false); }
        });
    }

    private void handleKey(KeyEvent event, boolean pressed) {
        int key = event.getKeyCode();
        if (key == KeyEvent.VK_R && pressed) {
            Message snapshot = state;
            if (snapshot.phase == Message.Phase.WON) send(Message.restart());
            return;
        }

        Message.Type input = null;
        if (role == Constants.ROLE_FIREBOY) {
            if (key == KeyEvent.VK_Q) input = setAndGet(leftPressed, pressed, Message.Type.MOVE_LEFT);
            if (key == KeyEvent.VK_D) input = setAndGet(rightPressed, pressed, Message.Type.MOVE_RIGHT);
            if (key == KeyEvent.VK_Z) input = setAndGet(jumpPressed, pressed, Message.Type.JUMP);
        } else if (role == Constants.ROLE_WATERGIRL) {
            if (key == KeyEvent.VK_LEFT) input = setAndGet(leftPressed, pressed, Message.Type.MOVE_LEFT);
            if (key == KeyEvent.VK_RIGHT) input = setAndGet(rightPressed, pressed, Message.Type.MOVE_RIGHT);
            if (key == KeyEvent.VK_UP) input = setAndGet(jumpPressed, pressed, Message.Type.JUMP);
        }
        if (input != null) send(Message.input(input, pressed));
    }

    private static Message.Type setAndGet(AtomicBoolean flag, boolean pressed, Message.Type type) {
        if (flag.getAndSet(pressed) == pressed) return null;
        return type;
    }

    private void send(Message message) {
        ClientConnection current = connection;
        if (current != null && current.isConnected()) current.send(message);
    }

    private void connectionLoop() {
        boolean triedLocalServer = false;
        while (running.get()) {
            ClientConnection current = connection;
            if (current == null || !current.isConnected()) {
                if (current != null) current.close();
                setConnectionStatus("Connexion à " + host + ":" + Constants.DEFAULT_PORT + "…");
                ClientConnection next = new ClientConnection(new ClientConnection.Listener() {
                    @Override public void onState(Message snapshot) {
                        state = snapshot;
                        SwingUtilities.invokeLater(GamePanel.this::repaint);
                    }

                    @Override public void onConnectionLost(String reason) {
                        setConnectionStatus("Connexion perdue (« " + reason + " »). Nouvelle tentative…");
                    }
                });
                try {
                    ClientConnection.Welcome welcome = next.connect(host, Constants.DEFAULT_PORT, playerName, requestedRole);
                    if (!running.get()) {
                        next.close();
                        return;
                    }
                    role = welcome.role;
                    leftPressed.set(false);
                    rightPressed.set(false);
                    jumpPressed.set(false);
                    connection = next;
                    next.start();
                    setConnectionStatus("Connecté comme " + welcome.name + " — "
                            + (role == Constants.ROLE_FIREBOY ? "Fireboy" : "Watergirl"));
                } catch (Exception failure) {
                    next.close();
                    String detail = failure.getMessage();
                    if (!triedLocalServer && isLocalHost(host) && failure instanceof java.net.ConnectException) {
                        triedLocalServer = true;
                        setConnectionStatus("Démarrage du serveur local…");
                        try {
                            MainServer.startEmbedded();
                            continue;
                        } catch (Exception startFailure) {
                            setConnectionStatus("Impossible de démarrer le serveur local : "
                                    + startFailure.getMessage());
                            sleepBeforeRetry();
                            continue;
                        }
                    }
                    if (detail != null && detail.contains("requested role is already connected")) {
                        setConnectionStatus("Ce personnage est déjà pris. Fermez cette fenêtre et choisissez l’autre rôle.");
                        return;
                    }
                    if (detail != null && detail.contains("already has two players")) {
                        setConnectionStatus("Fireboy et Watergirl sont déjà connectés.");
                        return;
                    } else {
                        setConnectionStatus("Serveur indisponible à " + host + ":"
                                + Constants.DEFAULT_PORT + ". Nouvelle tentative…");
                    }
                    sleepBeforeRetry();
                }
            } else {
                sleepQuietly(500);
            }
        }
    }

    private static boolean isLocalHost(String host) {
        return "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host)
                || "::1".equals(host)
                || "[::1]".equals(host);
    }

    private void sleepBeforeRetry() {
        sleepQuietly(2000);
    }

    private static void sleepQuietly(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void setConnectionStatus(String text) {
        connectionStatus = text;
        SwingUtilities.invokeLater(this::repaint);
    }

    public void close() {
        running.set(false);
        ClientConnection current = connection;
        if (current != null) current.close();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Message snapshot = state;

        for (int row = 0; row < map.rows(); row++) {
            for (int col = 0; col < map.cols(); col++) {
                drawTile(g, snapshot, col, row, map.at(col, row));
            }
        }

        if (snapshot.players != null) {
            for (PlayerState player : snapshot.players) {
                if (player != null && player.connected && player.alive) drawPlayer(g, player);
            }
        }

        int hudY = map.rows() * LevelMap.TILE;
        g.setColor(new Color(29, 32, 43));
        g.fillRect(0, hudY, getWidth(), 58);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.setColor(Color.WHITE);
        String roleText = role < 0 ? "En attente du rôle" : role == 0 ? "Vous : Fireboy (Q/D/Z)" : "Vous : Watergirl (←/→/↑)";
        g.drawString(roleText + "   |   Gemmes : " + snapshot.gemsCollected + "/" + snapshot.totalGems
                + "   |   Temps : " + formatTime(snapshot.elapsedMillis), 12, hudY + 20);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString(connectionStatus, 12, hudY + 42);

        String banner = snapshot.banner == null ? "" : snapshot.banner;
        if (snapshot.phase == Message.Phase.WAITING && banner.isEmpty()) banner = "En attente du deuxième joueur…";
        if (snapshot.phase == Message.Phase.WON) {
            banner = "Niveau terminé ! Score : " + (snapshot.score < 0 ? "calcul en cours…" : snapshot.score + " — " + snapshot.rank)
                    + "   |   R : rejouer";
        }
        if (!banner.isEmpty()) {
            int boxY = getHeight() / 2 - 27;
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRoundRect(100, boxY, getWidth() - 200, 54, 14, 14);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 17));
            int textWidth = g.getFontMetrics().stringWidth(banner);
            g.drawString(banner, Math.max(12, (getWidth() - textWidth) / 2), boxY + 34);
        }
        g.dispose();
    }

    private void drawTile(Graphics2D g, Message snapshot, int col, int row, char tile) {
        int size = LevelMap.TILE;
        int x = col * size;
        int y = row * size;
        switch (tile) {
            case LevelMap.WALL:
                g.setColor(new Color(125, 118, 112)); g.fillRect(x, y, size, size);
                g.setColor(new Color(85, 80, 76)); g.drawRect(x, y, size, size); break;
            case LevelMap.LAVA:
                g.setColor(new Color(255, 110, 30)); g.fillRect(x, y + 10, size, size - 10); break;
            case LevelMap.WATER:
                g.setColor(new Color(70, 160, 255)); g.fillRect(x, y + 10, size, size - 10); break;
            case LevelMap.POISON:
                g.setColor(new Color(160, 70, 220)); g.fillRect(x, y + 10, size, size - 10); break;
            case LevelMap.GEM:
                int index = gemIndex(col, row);
                if (snapshot.gems == null || index < 0 || index >= snapshot.gems.length || !snapshot.gems[index]) {
                    g.setColor(new Color(255, 210, 40));
                    int[] xs = {x + 20, x + 32, x + 20, x + 8};
                    int[] ys = {y + 8, y + 20, y + 32, y + 20};
                    g.fillPolygon(xs, ys, 4);
                }
                break;
            case LevelMap.DOOR_1:
            case LevelMap.DOOR_2:
                int door = tile == LevelMap.DOOR_1 ? 0 : 1;
                boolean open = snapshot.doors != null && door < snapshot.doors.length && snapshot.doors[door];
                g.setColor(open ? new Color(70, 180, 120, 90) : new Color(95, 150, 110));
                g.fillRect(x + 5, y + 2, size - 10, size - 2);
                g.setColor(new Color(35, 80, 55)); g.drawRect(x + 5, y + 2, size - 10, size - 2); break;
            case LevelMap.BUTTON_1:
            case LevelMap.BUTTON_2:
                g.setColor(new Color(235, 190, 60)); g.fillRect(x + 4, y + size - 10, size - 8, 8); break;
            case LevelMap.EXIT_FIRE:
            case LevelMap.EXIT_WATER:
                g.setColor(tile == LevelMap.EXIT_FIRE ? FIRE_COLOR : WATER_COLOR);
                g.fillRoundRect(x + 6, y + 2, size - 12, size - 2, 12, 12);
                g.setColor(Color.BLACK); g.drawRoundRect(x + 6, y + 2, size - 12, size - 2, 12, 12); break;
            default: break;
        }
    }

    private int gemIndex(int col, int row) {
        java.util.List<int[]> gems = map.getGemTiles();
        for (int i = 0; i < gems.size(); i++) {
            int[] tile = gems.get(i);
            if (tile[0] == col && tile[1] == row) return i;
        }
        return -1;
    }

    private static void drawPlayer(Graphics2D g, PlayerState player) {
        int width = Constants.PLAYER_WIDTH;
        int height = Constants.PLAYER_HEIGHT;
        g.setColor(player.role == Constants.ROLE_FIREBOY ? FIRE_COLOR : WATER_COLOR);
        g.fillRoundRect((int) player.x, (int) player.y, width, height, 8, 8);
        g.setColor(Color.BLACK);
        g.drawRoundRect((int) player.x, (int) player.y, width, height, 8, 8);
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.drawString(player.name, (int) player.x - 4, (int) player.y - 4);
    }

    private static String formatTime(long millis) {
        long seconds = Math.max(0, millis / 1000);
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
