package client;

import game.LevelMap;
import game.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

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
        setBackground(new Color(40, 44, 58));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int k = e.getKeyCode();

                if (k == KeyEvent.VK_Z && fireboy.onGround) fireboy.vy = JUMP_SPEED;
                if (k == KeyEvent.VK_Q) fireboy.vx = -MOVE_SPEED;
                if (k == KeyEvent.VK_D) fireboy.vx = +MOVE_SPEED;

                if (k == KeyEvent.VK_UP && watergirl.onGround) watergirl.vy = JUMP_SPEED;
                if (k == KeyEvent.VK_LEFT)  watergirl.vx = -MOVE_SPEED;
                if (k == KeyEvent.VK_RIGHT) watergirl.vx = +MOVE_SPEED;

                if (k == KeyEvent.VK_R) recommencer();
            }

            @Override
            public void keyReleased(KeyEvent e) {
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
        }
    }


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


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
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
    }
}