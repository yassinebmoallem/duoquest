package client;

import game.LevelMap;
import game.Player;
<<<<<<< HEAD
=======
import network.ClientConnection;
import network.Constants;
import network.Message;
>>>>>>> server_only

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
<<<<<<< HEAD

public class GamePanel extends JPanel {


    private LevelMap map = new LevelMap();
    private final Player fireboy;
    private final Player watergirl;

    private static final double GRAVITY = 0.6;
    private static final double JUMP_SPEED = -14.0;
    private static final double MOVE_SPEED = 4.0;
    private static final double MAX_FALL = 15.0;

    private int gemmes = 0;
    private boolean niveauTermine = false;

    public GamePanel() {
        int[] sf = map.depart('F');
        int[] sw = map.depart('A');
        fireboy   = new Player(sf[0], sf[1], true);
        watergirl = new Player(sw[0], sw[1], false);

        setPreferredSize(new Dimension(
                map.cols() * LevelMap.TILE,
                map.rows() * LevelMap.TILE));
=======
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
>>>>>>> server_only
        setBackground(new Color(40, 44, 58));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
<<<<<<< HEAD
                int k = e.getKeyCode();

                if (k == KeyEvent.VK_Z && fireboy.onGround) fireboy.vy = JUMP_SPEED;
                if (k == KeyEvent.VK_Q) fireboy.vx = -MOVE_SPEED;
                if (k == KeyEvent.VK_D) fireboy.vx = +MOVE_SPEED;

                if (k == KeyEvent.VK_UP && watergirl.onGround) watergirl.vy = JUMP_SPEED;
                if (k == KeyEvent.VK_LEFT)  watergirl.vx = -MOVE_SPEED;
                if (k == KeyEvent.VK_RIGHT) watergirl.vx = +MOVE_SPEED;

                if (k == KeyEvent.VK_R) recommencer();
=======
                handleKey(e.getKeyCode(), true);
>>>>>>> server_only
            }

            @Override
            public void keyReleased(KeyEvent e) {
<<<<<<< HEAD
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_Q || k == KeyEvent.VK_D) fireboy.vx = 0;
                if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT) watergirl.vx = 0;
            }
        });


        new Timer(16, e -> {
            if (!niveauTermine) {
                maj(fireboy);
                maj(watergirl);
                verifierSortie();
            }
            repaint();
        }).start();
    }


    private void maj(Player p) {

        p.vy += GRAVITY;
        if (p.vy > MAX_FALL) p.vy = MAX_FALL;

        deplacer(p, p.vx, 0);
        deplacer(p, 0, p.vy);

        ramasserGemmes(p);

        int tx = (int) ((p.x + p.w / 2.0) / LevelMap.TILE);
        int ty = (int) ((p.y + p.h - 4) / LevelMap.TILE);
        char c = map.at(tx, ty);

        if (c == 'L' && !p.estFire)  mort(p);
        if (c == 'E' &&  p.estFire)  mort(p);
        if (c == 'V')                mort(p);
    }


    public void deplacer(Player p, double dx, double dy) {
        int T = LevelMap.TILE;

        p.x += dx;
        if (dx > 0) {
            int tx = (int) ((p.x + p.w) / T);
            int ty1 = (int) (p.y / T);
            int ty2 = (int) ((p.y + p.h - 1) / T);
            if (map.isSolid(tx, ty1) || map.isSolid(tx, ty2)) {
                p.x = tx * T - p.w - 0.01;
                p.vx = 0;
            }
        } else if (dx < 0) {
            int tx = (int) (p.x / T);
            int ty1 = (int) (p.y / T);
            int ty2 = (int) ((p.y + p.h - 1) / T);
            if (map.isSolid(tx, ty1) || map.isSolid(tx, ty2)) {
                p.x = (tx + 1) * T + 0.01;
                p.vx = 0;
            }
        }

        p.y += dy;
        if (dy != 0) p.onGround = false;
        if (dy > 0) {
            int ty = (int) ((p.y + p.h) / T);
            int tx1 = (int) (p.x / T);
            int tx2 = (int) ((p.x + p.w - 1) / T);
            if (map.isSolid(tx1, ty) || map.isSolid(tx2, ty)) {
                p.y = ty * T - p.h - 0.01;
                p.vy = 0;
                p.onGround = true;
            }
        } else if (dy < 0) {
            int ty = (int) (p.y / T);
            int tx1 = (int) (p.x / T);
            int tx2 = (int) ((p.x + p.w - 1) / T);
            if (map.isSolid(tx1, ty) || map.isSolid(tx2, ty)) {
                p.y = (ty + 1) * T + 0.01;
                p.vy = 0;
            }
=======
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
>>>>>>> server_only
        }
    }


<<<<<<< HEAD
    private void ramasserGemmes(Player p) {
        int T = LevelMap.TILE;
        int x1 = (int) (p.x / T);
        int x2 = (int) ((p.x + p.w - 1) / T);
        int y1 = (int) (p.y / T);
        int y2 = (int) ((p.y + p.h - 1) / T);
        for (int ty = y1; ty <= y2; ty++) {
            for (int tx = x1; tx <= x2; tx++) {
                if (map.at(tx, ty) == 'G') {
                    map.prendreGemme(tx, ty);
                    gemmes++;
                }
            }
        }
    }


    private void verifierSortie() {
        int T = LevelMap.TILE;
        char cf = map.at((int) ((fireboy.x + fireboy.w / 2.0) / T), (int) ((fireboy.y + fireboy.h / 2.0) / T));
        char cw = map.at((int) ((watergirl.x + watergirl.w / 2.0) / T), (int) ((watergirl.y + watergirl.h / 2.0) / T));
        if (cf == 'f' && cw == 'a') niveauTermine = true;
    }


    private void recommencer() {
        map = new LevelMap();
        reinitialiser(fireboy, 'F');
        reinitialiser(watergirl, 'A');
        gemmes = 0;
        niveauTermine = false;
    }

    private void reinitialiser(Player p, char symbole) {
        int[] s = map.depart(symbole);
        p.x = s[0];
        p.y = s[1];
        p.vx = 0; p.vy = 0;
    }

    private void mort(Player p) {
        reinitialiser(p, p.estFire ? 'F' : 'A');
        System.out.println((p.estFire ? "Fireboy" : "Watergirl") + " est mort !");
    }

=======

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
>>>>>>> server_only

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
<<<<<<< HEAD
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        for (int ty = 0; ty < map.rows(); ty++) {
            for (int tx = 0; tx < map.cols(); tx++) {
                char c = map.at(tx, ty);
                int px = tx * LevelMap.TILE;
                int py = ty * LevelMap.TILE;

                if (c == '#') {
                    g2d.setColor(new Color(125, 118, 112));
                    g2d.fillRect(px, py, LevelMap.TILE, LevelMap.TILE);
                    g2d.setColor(new Color(85, 80, 76));
                    g2d.drawRect(px, py, LevelMap.TILE, LevelMap.TILE);
                } else if (c == 'L') {
                    g2d.setColor(new Color(255, 110, 30));
                    g2d.fillRect(px, py + 10, LevelMap.TILE, LevelMap.TILE - 10);
                } else if (c == 'E') {
                    g2d.setColor(new Color(70, 160, 255));
                    g2d.fillRect(px, py + 10, LevelMap.TILE, LevelMap.TILE - 10);
                } else if (c == 'V') {
                    g2d.setColor(new Color(160, 70, 220));
                    g2d.fillRect(px, py + 10, LevelMap.TILE, LevelMap.TILE - 10);
                } else if (c == 'f' || c == 'a') {
                    // porte de sortie : rouge pour Fireboy, bleue pour Watergirl
                    g2d.setColor(c == 'f' ? new Color(255, 80, 80) : new Color(80, 150, 255));
                    g2d.fillRoundRect(px + 6, py + 2, LevelMap.TILE - 12, LevelMap.TILE - 2, 12, 12);
                    g2d.setColor(Color.BLACK);
                    g2d.drawRoundRect(px + 6, py + 2, LevelMap.TILE - 12, LevelMap.TILE - 2, 12, 12);
                } else if (c == 'G') {
                    g2d.setColor(new Color(255, 210, 40));
                    int[] xs = { px + 20, px + 32, px + 20, px + 8 };
                    int[] ys = { py + 8,  py + 20, py + 32, py + 20 };
                    g2d.fillPolygon(xs, ys, 4);
                }
            }
        }

        dessinerJoueur(g2d, fireboy,   new Color(255, 80, 80));
        dessinerJoueur(g2d, watergirl, new Color(80, 150, 255));

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("Fireboy : WASD  |  Watergirl : flèches  |  R : recommencer", 20, 22);
        g2d.drawString("Gemmes : " + gemmes, 20, 44);

        if (niveauTermine) {
            g2d.setColor(new Color(0, 0, 0, 170));
            g2d.fillRect(0, getHeight() / 2 - 50, getWidth(), 100);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            g2d.drawString("Niveau terminé !  Gemmes : " + gemmes, getWidth() / 2 - 230, getHeight() / 2 + 10);
        }
    }

    private void dessinerJoueur(Graphics2D g2d, Player p, Color couleur) {
        g2d.setColor(couleur);
        g2d.fillRect((int) p.x, (int) p.y, p.w, p.h);
        g2d.setColor(Color.BLACK);
        g2d.drawRect((int) p.x, (int) p.y, p.w, p.h);
=======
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
>>>>>>> server_only
    }
}