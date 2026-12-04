package client;

import game.LevelMap;
import game.Player;
import network.ClientConnection;
import network.Constants;
import network.Message;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;

public class GamePanel extends JPanel implements ClientConnection.Listener {

    private final LevelMap map = new LevelMap();
    private final ClientConnection connection = new ClientConnection(this);
    private final int role;

    private volatile Message state;
    private boolean left, right, jump;

    public GamePanel(String host, String name) throws IOException {
        ClientConnection.Welcome welcome = connection.connect(host, Constants.DEFAULT_PORT, name);
        this.role = welcome.role;

        setPreferredSize(new Dimension(map.getCols() * Constants.TILE_SIZE,
                map.getRows() * Constants.TILE_SIZE));
        setBackground(new Color(40, 44, 58));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode(), true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                handleKey(e.getKeyCode(), false);
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                setInput(false, false, false);
            }
        });

        connection.start();
        new Timer(16, e -> repaint()).start();
    }

    private void handleKey(int k, boolean down) {
        boolean l = left, r = right, j = jump;

        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A || k == KeyEvent.VK_Q) l = down;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) r = down;
        if (k == KeyEvent.VK_UP || k == KeyEvent.VK_W || k == KeyEvent.VK_Z
                || k == KeyEvent.VK_SPACE) j = down;

        if (down && k == KeyEvent.VK_R) {
            connection.send(Message.restart());
        }

        setInput(l, r, j);
    }

    private void setInput(boolean l, boolean r, boolean j) {
        if (l != left) {
            left = l;
            connection.send(Message.input(Message.Type.MOVE_LEFT, l));
        }
        if (r != right) {
            right = r;
            connection.send(Message.input(Message.Type.MOVE_RIGHT, r));
        }
        if (j != jump) {
            jump = j;
            connection.send(Message.input(Message.Type.JUMP, j));
        }
    }



    @Override
    public void onState(Message m) {
        state = m;
    }

    @Override
    public void onConnectionLost(String reason) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, reason, "DuoQuest", JOptionPane.WARNING_MESSAGE);
            System.exit(0);
        });
    }

    // ---- Dessin ----

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        final int T = Constants.TILE_SIZE;
        final Message s = state;

        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                drawTile(g2, s, map.getTile(c, r), c * T, r * T);
            }
        }

        if (s == null) {
            drawCentered(g2, "Connexion...", getHeight() / 2, 28);
            return;
        }


        List<int[]> gemTiles = map.getGemTiles();
        for (int i = 0; i < gemTiles.size() && i < s.gems.length; i++) {
            if (s.gems[i]) continue;
            int cx = gemTiles.get(i)[0] * T + T / 2;
            int cy = gemTiles.get(i)[1] * T + T / 2;
            int h = Constants.GEM_SIZE / 2;
            g2.setColor(new Color(255, 210, 40));
            g2.fillPolygon(new int[]{cx, cx + h, cx, cx - h},
                    new int[]{cy - h, cy, cy + h, cy}, 4);
        }

        // Joueurs
        for (Player p : s.players) {
            if (p.connected) drawPlayer(g2, p);
        }

        drawHud(g2, s);
    }

    private void drawTile(Graphics2D g2, Message s, char t, int px, int py) {
        final int T = Constants.TILE_SIZE;
        final int inset = Constants.HAZARD_TOP_INSET;

        switch (t) {
            case '#':
                g2.setColor(new Color(125, 118, 112));
                g2.fillRect(px, py, T, T);
                g2.setColor(new Color(85, 80, 76));
                g2.drawRect(px, py, T, T);
                break;
            case 'L':
                g2.setColor(new Color(255, 110, 30));
                g2.fillRect(px, py + inset, T, T - inset);
                break;
            case 'W':
                g2.setColor(new Color(70, 160, 255));
                g2.fillRect(px, py + inset, T, T - inset);
                break;
            case 'P':
                g2.setColor(new Color(110, 220, 80));
                g2.fillRect(px, py + inset, T, T - inset);
                break;
            case '1':
            case '2': {
                int id = t == '1' ? 0 : 1;
                boolean pressed = s != null && s.buttons != null && s.buttons[id];
                int h = pressed ? 3 : Constants.BUTTON_HEIGHT;
                g2.setColor(id == 0 ? new Color(230, 90, 90) : new Color(90, 150, 230));
                g2.fillRect(px + 4, py + T - h, T - 8, h);
                break;
            }
            case 'A':
            case 'B': {
                int id = LevelMap.doorId(t);
                boolean open = s != null && s.doors != null && s.doors[id];
                Color col = id == 0 ? new Color(200, 80, 80) : new Color(80, 130, 200);
                g2.setColor(col);
                if (open) {
                    g2.drawRect(px + 8, py, T - 16, T - 1);
                } else {
                    g2.fillRect(px + 8, py, T - 16, T);
                }
                break;
            }
            case 'X':
                g2.setColor(new Color(255, 90, 60));
                g2.drawRect(px + 4, py + 2, T - 8, T - 4);
                g2.drawString("F", px + T / 2 - 4, py + T / 2 + 5);
                break;
            case 'Y':
                g2.setColor(new Color(80, 160, 255));
                g2.drawRect(px + 4, py + 2, T - 8, T - 4);
                g2.drawString("W", px + T / 2 - 5, py + T / 2 + 5);
                break;
            default:
                break;
        }
    }

    private void drawPlayer(Graphics2D g2, Player p) {
        int x = (int) p.x;
        int y = (int) p.y;

        g2.setColor(p.role == 0 ? new Color(255, 80, 80) : new Color(80, 150, 255));
        g2.fillRect(x, y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);
        g2.setColor(Color.BLACK);
        g2.drawRect(x, y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);

        int eyeX = p.facing > 0 ? x + Constants.PLAYER_WIDTH - 9 : x + 4;
        g2.setColor(Color.WHITE);
        g2.fillOval(eyeX, y + 7, 6, 6);

        if (p.role == role) {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            g2.drawString("VOUS", x - 2, y - 4);
        }
    }

    private void drawHud(Graphics2D g2, Message s) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 14));

        long secs = s.elapsedMillis / 1000;
        String me = role == 0 ? "Fireboy" : "Watergirl";
        g2.drawString(me + "  |  Temps " + String.format("%02d:%02d", secs / 60, secs % 60)
                + "  |  Gemmes " + s.gemsCollected + "/" + s.totalGems
                + "  |  Morts " + s.deaths, 14, 22);

        if (s.banner != null && !s.banner.isEmpty() && s.phase != Message.Phase.WON) {
            drawCentered(g2, s.banner, 60, 22);
        }

        if (s.phase == Message.Phase.WON) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, getWidth(), getHeight());

            int y = 120;
            g2.setColor(Color.WHITE);
            drawCentered(g2, "NIVEAU TERMINE !", y, 32);
            y += 44;

            if (s.score >= 0) {
                drawCentered(g2, "Score : " + s.score + "   Rang : " + s.rank, y, 22);
                y += 34;
            }
            if (s.scoreInfo != null && !s.scoreInfo.isEmpty()) {
                drawCentered(g2, s.scoreInfo, y, 14);
                y += 30;
            }
            if (s.leaderboard != null && !s.leaderboard.isEmpty()) {
                drawCentered(g2, "Classement", y, 18);
                y += 26;
                for (String line : s.leaderboard.split("\n")) {
                    drawCentered(g2, line, y, 16);
                    y += 22;
                }
            }
            drawCentered(g2, "Appuyez sur R pour rejouer", y + 20, 16);
        }
    }

    private void drawCentered(Graphics2D g2, String text, int y, int size) {
        g2.setFont(new Font("Arial", Font.BOLD, size));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, y);
    }
}