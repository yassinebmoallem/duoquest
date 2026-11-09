package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel {
    private int fireboyX = 100, fireboyY = 400;
    private int watergirlX = 150, watergirlY = 400;
    private int playerSize = 32;

    public GamePanel() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(new Color(40, 44, 58));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                if (e.getKeyCode() == KeyEvent.VK_A) fireboyX -= 5;
                if (e.getKeyCode() == KeyEvent.VK_D) fireboyX += 5;
                if (e.getKeyCode() == KeyEvent.VK_W) fireboyY -= 5;
                if (e.getKeyCode() == KeyEvent.VK_S) fireboyY += 5;

                if (e.getKeyCode() == KeyEvent.VK_LEFT) watergirlX -= 5;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) watergirlX += 5;
                if (e.getKeyCode() == KeyEvent.VK_UP) watergirlY -= 5;
                if (e.getKeyCode() == KeyEvent.VK_DOWN) watergirlY += 5;

                if (fireboyX < 0) fireboyX = 0;
                if (fireboyX > getWidth() - playerSize)
                    fireboyX = getWidth() - playerSize;

                if (fireboyY < 0) fireboyY = 0;
                if (fireboyY > getHeight() - playerSize)
                    fireboyY = getHeight() - playerSize;

                if (watergirlX < 0) watergirlX = 0;
                if (watergirlX > getWidth() - playerSize)
                    watergirlX = getWidth() - playerSize;

                if (watergirlY < 0) watergirlY = 0;
                if (watergirlY > getHeight() - playerSize)
                    watergirlY = getHeight() - playerSize;

                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(new Color(60, 80, 60));
        g2d.fillRect(0, 500, 800, 100);

        g2d.setColor(new Color(255, 200, 0));
        g2d.fillOval(300, 350, 16, 16);




        g2d.setColor(new Color(255, 80, 80));
        g2d.fillRect(fireboyX, fireboyY, playerSize, playerSize);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(fireboyX, fireboyY, playerSize, playerSize);

        g2d.setColor(new Color(80, 150, 255));
        g2d.fillRect(watergirlX, watergirlY, playerSize, playerSize);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(watergirlX, watergirlY, playerSize, playerSize);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("Utilisez WASD pour déplacer Fireboy", 20, 30);
        g2d.drawString("Position X de Fireboy : " + fireboyX, 20, 60);
    }
}