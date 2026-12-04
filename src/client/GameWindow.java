package client;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GameWindow extends JFrame {
    private final GamePanel gamePanel;

    public GameWindow(String host, String playerName, int requestedRole) {
        super("DuoQuest — Jeu coopératif en réseau");
        gamePanel = new GamePanel(host, playerName, requestedRole);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setContentPane(gamePanel);
        pack();
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent event) {
                SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
            }
            @Override public void windowClosed(WindowEvent event) { gamePanel.close(); }
        });
    }

    public static void main(String[] args) {
        MainClient.main(args);
    }
}
