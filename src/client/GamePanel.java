package client;

import game.LevelMap;
import game.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel {


    private final LevelMap map = new LevelMap();
    private final Player fireboy   = new Player(100, 400, true);
    private final Player watergirl = new Player(150, 400, false);

    private static final double GRAVITY = 0.6;
    private static final double JUMP_SPEED = -11.0;
    private static final double MOVE_SPEED = 4.0;

    public GamePanel() {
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
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_A || k == KeyEvent.VK_D) fireboy.vx = 0;
                if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT) watergirl.vx = 0;
            }
        });


        new Timer(16, e -> {
            maj(fireboy);
            maj(watergirl);
            repaint();
        }).start();
    }


    private void maj(Player p) {
        if (!p.onGround) p.vy += GRAVITY;

        deplacer(p, p.vx, 0);
        deplacer(p, 0, p.vy);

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
        p.onGround = false;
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


    private void mort(Player p) {
        p.x = p.estFire ? 100 : 150;
        p.y = 400;
        p.vx = 0; p.vy = 0;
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
        g2d.drawString("Fireboy : WASD  |  Watergirl : flèches", 20, 22);
        g2d.drawString("Fire X : " + (int) fireboy.x + "   Water X : " + (int) watergirl.x, 20, 44);
    }

    private void dessinerJoueur(Graphics2D g2d, Player p, Color couleur) {
        g2d.setColor(couleur);
        g2d.fillRect((int) p.x, (int) p.y, p.w, p.h);
        g2d.setColor(Color.BLACK);
        g2d.drawRect((int) p.x, (int) p.y, p.w, p.h);
    }
}