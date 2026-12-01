package client;

import game.Constants;
import game.Level;
import network.Message;
import game.Player;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.util.concurrent.atomic.AtomicInteger;

public class GamePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int T = Constants.TILE_SIZE;

    private static final Color BG_TOP = new Color(22, 24, 44);
    private static final Color BG_BOTTOM = new Color(44, 36, 66);
    private static final Color WALL = new Color(110, 100, 95);
    private static final Color WALL_EDGE = new Color(70, 62, 58);
    private static final Color LAVA = new Color(240, 90, 20);
    private static final Color LAVA_TOP = new Color(255, 170, 40);
    private static final Color WATER = new Color(40, 120, 235);
    private static final Color WATER_TOP = new Color(130, 190, 255);
    private static final Color POISON = new Color(80, 200, 80);  // ✅ NOUVEAU
    private static final Color POISON_TOP = new Color(150, 255, 150);  // ✅ NOUVEAU
    private static final Color FIREBOY = new Color(220, 40, 40);
    private static final Color WATERGIRL = new Color(40, 110, 230);
    private static final Color GEM = new Color(255, 225, 60);
    private static final Color HUD_BG = new Color(10, 10, 20, 215);
    private static final Color[] DOOR_COLORS = { new Color(235, 190, 40), new Color(170, 80, 220) };

    private static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_BIG = new Font("SansSerif", Font.BOLD, 44);
    private static final Font FONT_MEDIUM = new Font("SansSerif", Font.BOLD, 22);

    private final Level level = new Level();
    private final int myRole;
    private final String myName;
    private final String serverInfo;

    private volatile Message snapshot;
    private volatile String connectionLost;
    private final AtomicInteger messageCounter = new AtomicInteger();
    private volatile int messagesPerSecond;
    private long lastRateCheck = System.nanoTime();
    private final Timer repaintTimer;
    private long animFrame = 0;  // ✅ NOUVEAU : pour l'animation

    public GamePanel(int myRole, String myName, String serverInfo) {
        this.myRole = myRole;
        this.myName = myName;
        this.serverInfo = serverInfo;
        setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setFocusable(true);
        repaintTimer = new Timer(1000 / Constants.SERVER_FPS, e -> {
            long now = System.nanoTime();
            if (now - lastRateCheck >= 1_000_000_000L) {
                messagesPerSecond = messageCounter.getAndSet(0);
                lastRateCheck = now;
            }
            animFrame++;  // ✅ NOUVEAU : incrémente l'animation
            repaint();
        });
        repaintTimer.start();
    }

    public void setSnapshot(Message m) {
        snapshot = m;
        messageCounter.incrementAndGet();
    }

    public void setConnectionLost(String reason) {
        connectionLost = reason;
    }

    public void stop() {
        repaintTimer.stop();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM));
        g.fillRect(0, 0, getWidth(), getHeight());

        Message s = snapshot;
        drawTiles(g, s);
        drawGems(g, s);
        drawPlayers(g, s);  // ✅ MODIFIÉ : avec animation
        drawHud(g, s);
        drawOverlay(g, s);
        g.dispose();
    }

    private void drawTiles(Graphics2D g, Message s) {
        for (int r = 0; r < level.getRows(); r++) {
            for (int c = 0; c < level.getCols(); c++) {
                int x = c * T;
                int y = r * T;
                char t = level.getTile(c, r);
                switch (t) {
                    case Level.WALL:
                        g.setColor(WALL);
                        g.fillRect(x, y, T, T);
                        g.setColor(WALL_EDGE);
                        g.drawRect(x, y, T - 1, T - 1);
                        break;
                    case Level.LAVA:
                        drawPool(g, x, y, LAVA, LAVA_TOP);
                        break;
                    case Level.WATER:
                        drawPool(g, x, y, WATER, WATER_TOP);
                        break;
                    case Level.POISON:  // ✅ NOUVEAU
                        drawPool(g, x, y, POISON, POISON_TOP);
                        break;
                    case Level.DOOR_1:
                    case Level.DOOR_2:
                        int id = Level.doorId(t);
                        drawDoor(g, x, y, id, s != null && s.doors != null && s.doors[id]);
                        break;
                    case Level.BUTTON_1:
                        drawButton(g, x, y, 0, s != null && s.buttons != null && s.buttons[0]);
                        break;
                    case Level.BUTTON_2:
                        drawButton(g, x, y, 1, s != null && s.buttons != null && s.buttons[1]);
                        break;
                    case Level.EXIT_FIRE:
                        drawExit(g, x, y, FIREBOY, "FIRE");
                        break;
                    case Level.EXIT_WATER:
                        drawExit(g, x, y, WATERGIRL, "WATER");
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private void drawPool(Graphics2D g, int x, int y, Color body, Color top) {
        int inset = Constants.HAZARD_TOP_INSET;
        g.setColor(body);
        g.fillRect(x, y + inset, T, T - inset);
        g.setColor(top);
        g.fillRect(x, y + inset, T, 4);
    }

    private void drawDoor(Graphics2D g, int x, int y, int id, boolean open) {
        Color c = DOOR_COLORS[id];
        if (open) {
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 60));
            g.fillRect(x + 12, y, T - 24, T);
            g.setColor(c);
            g.drawRect(x + 12, y, T - 25, T - 1);
        } else {
            g.setColor(c);
            g.fillRect(x + 6, y, T - 12, T);
            g.setColor(c.darker());
            g.drawRect(x + 6, y, T - 13, T - 1);
            g.drawLine(x + 6, y + T / 2, x + T - 7, y + T / 2);
        }
    }

    private void drawButton(Graphics2D g, int x, int y, int id, boolean pressed) {
        int h = pressed ? Constants.BUTTON_PRESSED_HEIGHT : Constants.BUTTON_HEIGHT;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x + 2, y + T - 4, T - 4, 4);
        g.setColor(pressed ? DOOR_COLORS[id].darker() : DOOR_COLORS[id]);
        g.fillRoundRect(x + 6, y + T - 4 - h, T - 12, h, 6, 6);
    }

    private void drawExit(Graphics2D g, int x, int y, Color color, String label) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(x + 4, y + 2, T - 8, T - 2, 14, 14);
        g.setColor(color);
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(x + 4, y + 2, T - 8, T - 2, 14, 14);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font("SansSerif", Font.BOLD, 9));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, x + (T - fm.stringWidth(label)) / 2, y + T / 2 + 4);
    }

    private void drawGems(Graphics2D g, Message s) {
        java.util.List<int[]> tiles = level.getGemTiles();
        for (int i = 0; i < tiles.size(); i++) {
            if (s != null && s.gems != null && s.gems[i]) {
                continue;
            }
            int cx = tiles.get(i)[0] * T + T / 2;
            int cy = tiles.get(i)[1] * T + T / 2;
            int r = Constants.GEM_SIZE / 2 + 2;

            // ✅ NOUVEAU : animation de rotation du gem
            double rotation = Math.sin(animFrame * 0.1) * 0.3;
            int rx = (int) (r * Math.cos(rotation));
            int ry = (int) (r * Math.sin(rotation));

            Polygon diamond = new Polygon(
                    new int[] { cx, cx + rx, cx, cx - rx },
                    new int[] { cy - ry, cy, cy + ry, cy }, 4);
            g.setColor(GEM);
            g.fillPolygon(diamond);
            g.setColor(Color.ORANGE.darker());
            g.drawPolygon(diamond);
        }
    }

    private void drawPlayers(Graphics2D g, Message s) {
        if (s == null || s.players == null) {
            return;
        }
        for (Player p : s.players) {
            int x = (int) Math.round(p.x);
            int y = (int) Math.round(p.y);
            Color base = p.isFireboy() ? FIREBOY : WATERGIRL;

            if (!p.connected) {
                base = new Color(base.getRed(), base.getGreen(), base.getBlue(), 70);
            } else if (!p.alive) {
                base = Color.GRAY;
            }

            // ✅ NOUVEAU : animation de bounce quand le joueur marche
            int bounce = 0;
            if (p.onGround && p.alive) {
                bounce = (int) (Math.sin(animFrame * 0.3) * Constants.BOUNCE_HEIGHT);
            }

            g.setColor(base);
            g.fillRoundRect(x, y + bounce, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT, 8, 8);
            g.setColor(base.darker());
            g.drawRoundRect(x, y + bounce, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT, 8, 8);

            int eyeShift = p.facing > 0 ? 2 : -2;
            g.setColor(Color.WHITE);
            g.fillOval(x + 4 + eyeShift, y + 8 + bounce, 7, 8);
            g.fillOval(x + 15 + eyeShift, y + 8 + bounce, 7, 8);
            g.setColor(Color.BLACK);
            g.fillOval(x + 6 + eyeShift + (p.facing > 0 ? 1 : 0), y + 11 + bounce, 3, 4);
            g.fillOval(x + 17 + eyeShift + (p.facing > 0 ? 1 : 0), y + 11 + bounce, 3, 4);

            g.setFont(FONT_SMALL);
            FontMetrics fm = g.getFontMetrics();
            String label = p.name + (p.role == myRole ? " (you)" : "");
            g.setColor(Color.WHITE);
            int labelY = y - 5 + bounce - (p.role == Constants.ROLE_WATERGIRL ? 14 : 0);
            g.drawString(label, x + (Constants.PLAYER_WIDTH - fm.stringWidth(label)) / 2, labelY);
        }
    }

    private void drawHud(Graphics2D g, Message s) {
        g.setColor(HUD_BG);
        g.fillRect(0, 0, getWidth(), T);

        String me = "You: " + Constants.ROLE_NAMES[myRole].toUpperCase() + " (" + myName + ")";
        g.setFont(FONT_BOLD);
        g.setColor(myRole == Constants.ROLE_FIREBOY ? new Color(255, 120, 100) : new Color(120, 170, 255));
        g.drawString(me, 10, 17);

        g.setFont(FONT_SMALL);
        String partner = "Partner: waiting...";
        Color partnerColor = Color.ORANGE;
        if (s != null && s.players != null) {
            Player other = s.players[1 - myRole];
            partner = "Partner: " + other.roleName() + " (" + other.name + ") "
                    + (other.connected ? "ONLINE" : "OFFLINE");
            partnerColor = other.connected ? new Color(120, 220, 120) : Color.ORANGE;
        }
        g.setColor(partnerColor);
        g.drawString(partner, 10, 33);

        if (s != null) {
            long sec = s.elapsedMillis / 1000;
            String stats = String.format("Time %02d:%02d    Gems %d/%d    Deaths %d",
                    sec / 60, sec % 60, s.gemsCollected, s.totalGems, s.deaths);
            g.setFont(FONT_BOLD);
            g.setColor(Color.WHITE);
            drawCentered(g, stats, getWidth() / 2, 17);
            g.setFont(FONT_SMALL);
            g.setColor(Color.LIGHT_GRAY);
            drawCentered(g, "Arrows / WASD: move & jump   |   Enter: replay   |   Esc: menu", getWidth() / 2, 33);
        }

        boolean lost = connectionLost != null;
        g.setFont(FONT_BOLD);
        g.setColor(lost ? new Color(240, 90, 90) : new Color(120, 220, 120));
        String conn = lost ? "DISCONNECTED" : "TCP connected: " + serverInfo;
        g.drawString(conn, getWidth() - 10 - g.getFontMetrics().stringWidth(conn), 17);
        g.setFont(FONT_SMALL);
        g.setColor(Color.LIGHT_GRAY);
        String score = (s != null && s.score >= 0) ? "Score " + s.score + " (" + s.rank + ")" : "Score --";
        String net = "Net " + messagesPerSecond + " msg/s    " + score;
        g.drawString(net, getWidth() - 10 - g.getFontMetrics().stringWidth(net), 33);
    }

    private void drawOverlay(Graphics2D g, Message s) {
        if (connectionLost != null) {
            drawBox(g, "CONNECTION LOST", new Color(240, 90, 90),
                    connectionLost, "Press Esc to go back to the menu");
            return;
        }
        if (s == null) {
            drawBox(g, "CONNECTED", Color.WHITE, "Waiting for the first state from the server...", "");
            return;
        }
        switch (s.phase) {
            case WAITING:
                drawBox(g, "WAITING FOR THE OTHER PLAYER", Color.ORANGE,
                        "You are " + Constants.ROLE_NAMES[myRole] + ". Start a second client and connect to "
                                + serverInfo, "");
                break;
            case DEAD:
                drawBox(g, "YOU DIED", new Color(240, 90, 90), s.banner, "Restarting the level...");
                break;
            case WON:
                String scoreLine = s.score >= 0
                        ? "Score: " + s.score + "   Rank: " + s.rank
                        : "Computing score...";
                long sec = s.elapsedMillis / 1000;
                String details = String.format("Time %02d:%02d   Gems %d/%d   Deaths %d",
                        sec / 60, sec % 60, s.gemsCollected, s.totalGems, s.deaths);
                drawBox(g, "LEVEL COMPLETE!", new Color(120, 230, 120),
                        scoreLine + "     (" + details + ")",
                        s.scoreInfo + "    -    Press Enter to play again");
                break;
            default:
                break;
        }
    }

    private void drawBox(Graphics2D g, String title, Color titleColor, String line1, String line2) {
        int w = 900;
        int h = 170;
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;
        g.setColor(new Color(0, 0, 0, 205));
        g.fillRoundRect(x, y, w, h, 24, 24);
        g.setColor(titleColor);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, w, h, 24, 24);
        g.setStroke(new BasicStroke(1));
        g.setFont(FONT_BIG);
        g.setColor(titleColor);
        drawCentered(g, title, getWidth() / 2, y + 62);
        g.setFont(FONT_MEDIUM);
        g.setColor(Color.WHITE);
        drawCentered(g, line1, getWidth() / 2, y + 105);
        g.setFont(FONT_BOLD);
        g.setColor(Color.LIGHT_GRAY);
        drawCentered(g, line2, getWidth() / 2, y + 140);
    }

    private void drawCentered(Graphics2D g, String text, int cx, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, baselineY);
    }
}