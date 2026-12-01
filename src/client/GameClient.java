package client;

import game.Constants;
import network.ClientConnection;
import network.Message;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.io.IOException;

public class GameClient extends JFrame implements ClientConnection.Listener {

    private static final long serialVersionUID = 1L;
    private static final String CARD_MENU = "menu";
    private static final String CARD_GAME = "game";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final JTextField hostField;
    private final JTextField portField = new JTextField(String.valueOf(Constants.DEFAULT_PORT), 6);
    private final JTextField nameField = new JTextField(12);
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton connectButton = new JButton("Connect");
    private volatile GamePanel gamePanel;
    private InputHandler input;
    private final ClientConnection connection = new ClientConnection(this);

    public GameClient(String defaultHost) {
        super("DuoQuest - distributed co-op platformer (TCP + RMI)");
        hostField = new JTextField(defaultHost, 14);
        root.add(buildStartScreen(), CARD_MENU);
        setContentPane(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel buildStartScreen() {
        JPanel panel = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ((Graphics2D) g).setPaint(new GradientPaint(0, 0, new Color(22, 24, 44),
                        0, getHeight(), new Color(60, 30, 70)));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        panel.setBorder(BorderFactory.createEmptyBorder(60, 100, 40, 100));

        JLabel title = label("DuoQuest", 72, Font.BOLD, new Color(255, 140, 60));
        JLabel subtitle = label("Cooperative platformer  -  Fireboy & Watergirl on two computers",
                20, Font.PLAIN, Color.WHITE);
        JLabel tech = label("Distributed with TCP sockets (real-time sync) + Java RMI (score service)",
                15, Font.ITALIC, new Color(170, 200, 255));
        panel.add(title);
        panel.add(subtitle);
        panel.add(tech);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setOpaque(false);
        form.setMaximumSize(new Dimension(420, 120));
        form.add(label("Server address:", 16, Font.PLAIN, Color.WHITE));
        form.add(hostField);
        form.add(label("Server port:", 16, Font.PLAIN, Color.WHITE));
        form.add(portField);
        form.add(label("Your name:", 16, Font.PLAIN, Color.WHITE));
        form.add(nameField);
        form.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(form);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));

        connectButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        connectButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        connectButton.addActionListener(e -> onConnectClicked());
        panel.add(connectButton);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(Color.ORANGE);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(statusLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));

        String[] help = {
                "How to play",
                "The first client to connect is FIREBOY (red), the second is WATERGIRL (blue).",
                "Fireboy dies in water, Watergirl dies in lava. Gems give bonus points.",
                "Buttons open doors only while somebody stands on them - one player alone cannot finish.",
                "Both players must stand in their own exit door at the same time.",
                "Controls: Arrow keys or A / D to move, Up / W / Space to jump."
        };
        for (int i = 0; i < help.length; i++) {
            panel.add(label(help[i], i == 0 ? 17 : 14, i == 0 ? Font.BOLD : Font.PLAIN,
                    i == 0 ? Color.WHITE : new Color(200, 200, 210)));
        }
        return panel;
    }

    private JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }


    private void onConnectClicked() {
        final String host = hostField.getText().trim();
        final String name = nameField.getText().trim();
        if (host.isEmpty()) {
            statusLabel.setText("Please type the server address");
            return;
        }
        final int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid port number");
            return;
        }
        connectButton.setEnabled(false);
        statusLabel.setText("Connecting to " + host + ":" + port + " ...");

        new Thread(() -> connectInBackground(host, port, name), "connect").start();
    }

    private void connectInBackground(String host, int port, String name) {
        try {
            final ClientConnection.Welcome welcome = connection.connect(host, port, name);
            SwingUtilities.invokeLater(() -> startGame(welcome.role, welcome.name, host + ":" + port));
        } catch (IOException e) {
            failed("Connection failed: " + e.getMessage());
        }
    }

    private void failed(String message) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(message);
            connectButton.setEnabled(true);
        });
    }

    private void startGame(int role, String playerName, String serverInfo) {
        gamePanel = new GamePanel(role, playerName, serverInfo);
        input = new InputHandler(this);
        gamePanel.addKeyListener(input);
        gamePanel.addFocusListener(input.focusReleaser());
        root.add(gamePanel, CARD_GAME);
        cards.show(root, CARD_GAME);
        gamePanel.requestFocusInWindow();
        setTitle("DuoQuest - " + Constants.ROLE_NAMES[role] + " (" + playerName + ")");

        connection.start();
    }
    public void send(Message m) {
        connection.send(m);
    }
    public void returnToMenu() {
        connection.close();
        GamePanel panel = gamePanel;
        gamePanel = null;
        if (panel != null) {
            panel.stop();
            root.remove(panel);
        }
        statusLabel.setText("Disconnected.");
        connectButton.setEnabled(true);
        setTitle("DuoQuest - distributed co-op platformer (TCP + RMI)");
        cards.show(root, CARD_MENU);
    }



    @Override
    public void onState(Message state) {
        GamePanel panel = gamePanel;
        if (panel != null) {
            panel.setSnapshot(state);
        }
    }

    @Override
    public void onConnectionLost(String reason) {
        GamePanel panel = gamePanel;
        if (panel != null) {
            panel.setConnectionLost(reason);
        }
    }
}