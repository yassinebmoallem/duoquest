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