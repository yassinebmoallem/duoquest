package client;

<<<<<<< HEAD
import javax.swing.*;

public class GameWindow extends JFrame {
    public GameWindow() {
        setTitle("DuoQuest - Test");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        GamePanel gamePanel = new GamePanel();
        add(gamePanel);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow());
=======
import network.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class GameWindow extends JFrame {

    private final JTextField hostField;
    private final JTextField portField;
    private final JTextField nameField;
    private final JLabel statusLabel = new JLabel(" ");

    public GameWindow(String host) {
        super("DuoQuest - distributed co-op platformer (TCP + RMI)");

        hostField = new JTextField(host, 14);
        portField = new JTextField(String.valueOf(Constants.DEFAULT_PORT), 14);
        nameField = new JTextField("", 14);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(buildConnectPanel());
        pack();
        setLocationRelativeTo(null);
    }

    // ---------- Écran de connexion ----------

    private JPanel buildConnectPanel() {
        JPanel bg = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(22, 24, 46),
                        0, getHeight(), new Color(62, 30, 70)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bg.setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        box.add(centered(label("DuoQuest", 72, Font.BOLD, new Color(255, 140, 60))));
        box.add(Box.createVerticalStrut(10));
        box.add(centered(label("Cooperative platformer  -  Fireboy & Watergirl on two computers",
                22, Font.PLAIN, Color.WHITE)));
        box.add(centered(label("Distributed with TCP sockets (real-time sync) + Java RMI (score service)",
                16, Font.ITALIC, new Color(140, 170, 255))));
        box.add(Box.createVerticalStrut(40));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        addRow(form, 0, "Server address:", hostField);
        addRow(form, 1, "Server port:", portField);
        addRow(form, 2, "Your name:", nameField);
        box.add(centered(form));
        box.add(Box.createVerticalStrut(20));

        JButton connect = new JButton("Connect");
        connect.setFont(new Font("Arial", Font.BOLD, 22));
        connect.addActionListener(e -> connect());
        box.add(centered(connect));
        getRootPane().setDefaultButton(connect);

        box.add(Box.createVerticalStrut(10));
        statusLabel.setFont(new Font("Arial", Font.BOLD, 15));
        statusLabel.setForeground(new Color(255, 120, 120));
        box.add(centered(statusLabel));
        box.add(Box.createVerticalStrut(40));

        box.add(centered(label("How to play", 20, Font.BOLD, Color.WHITE)));
        box.add(Box.createVerticalStrut(6));
        String[] help = {
                "The first client to connect is FIREBOY (red), the second is WATERGIRL (blue).",
                "Fireboy dies in water, Watergirl dies in lava. Gems give bonus points.",
                "Buttons open doors only while somebody stands on them - one player alone cannot finish.",
                "Both players must stand in their own exit door at the same time.",
                "Controls: Arrow keys or A / D to move, Up / W / Space to jump."
        };
        for (String line : help) {
            box.add(centered(label(line, 16, Font.PLAIN, new Color(210, 205, 215))));
            box.add(Box.createVerticalStrut(3));
        }

        bg.add(box);
        return bg;
    }

    private void addRow(JPanel form, int row, String text, JTextField field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(6, 10, 6, 10);

        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        form.add(label(text, 20, Font.PLAIN, Color.WHITE), c);

        field.setFont(new Font("Arial", Font.PLAIN, 16));
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        form.add(field, c);
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", style, size));
        l.setForeground(color);
        return l;
    }

    private static JComponent centered(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    // ---------- Connexion ----------

    private void connect() {
        String host = hostField.getText().trim();
        String name = nameField.getText().trim();
        int port;

        if (host.isEmpty()) {
            statusLabel.setText("Please enter the server address.");
            return;
        }
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("The port must be a number.");
            return;
        }

        statusLabel.setForeground(Color.WHITE);
        statusLabel.setText("Connecting...");
        statusLabel.paintImmediately(statusLabel.getVisibleRect());

        try {
            final GamePanel panel = new GamePanel(host, port, name);

            getContentPane().removeAll();
            getRootPane().setDefaultButton(null);
            add(panel);
            pack();
            setLocationRelativeTo(null);
            revalidate();
            repaint();
            SwingUtilities.invokeLater(panel::requestFocusInWindow);
        } catch (IOException | RuntimeException e) {
            statusLabel.setForeground(new Color(255, 120, 120));
            statusLabel.setText("Connection failed: " + e.getMessage());
        }
    }
}package client;

import network.Constants;

import javax.swing.*;
        import java.awt.*;
        import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class GameWindow extends JFrame {

    private final JTextField hostField;
    private final JTextField portField;
    private final JTextField nameField;
    private final JLabel statusLabel = new JLabel(" ");

    public GameWindow(String host) {
        super("DuoQuest - distributed co-op platformer (TCP + RMI)");

        hostField = new JTextField(host, 14);
        portField = new JTextField(String.valueOf(Constants.DEFAULT_PORT), 14);
        nameField = new JTextField("", 14);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(buildConnectPanel());
        pack();
        setLocationRelativeTo(null);
    }

    // ---------- Écran de connexion ----------

    private JPanel buildConnectPanel() {
        JPanel bg = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(22, 24, 46),
                        0, getHeight(), new Color(62, 30, 70)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bg.setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        box.add(centered(label("DuoQuest", 72, Font.BOLD, new Color(255, 140, 60))));
        box.add(Box.createVerticalStrut(10));
        box.add(centered(label("Cooperative platformer  -  Fireboy & Watergirl on two computers",
                22, Font.PLAIN, Color.WHITE)));
        box.add(centered(label("Distributed with TCP sockets (real-time sync) + Java RMI (score service)",
                16, Font.ITALIC, new Color(140, 170, 255))));
        box.add(Box.createVerticalStrut(40));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        addRow(form, 0, "Server address:", hostField);
        addRow(form, 1, "Server port:", portField);
        addRow(form, 2, "Your name:", nameField);
        box.add(centered(form));
        box.add(Box.createVerticalStrut(20));

        JButton connect = new JButton("Connect");
        connect.setFont(new Font("Arial", Font.BOLD, 22));
        connect.addActionListener(e -> connect());
        box.add(centered(connect));
        getRootPane().setDefaultButton(connect);

        box.add(Box.createVerticalStrut(10));
        statusLabel.setFont(new Font("Arial", Font.BOLD, 15));
        statusLabel.setForeground(new Color(255, 120, 120));
        box.add(centered(statusLabel));
        box.add(Box.createVerticalStrut(40));

        box.add(centered(label("How to play", 20, Font.BOLD, Color.WHITE)));
        box.add(Box.createVerticalStrut(6));
        String[] help = {
                "The first client to connect is FIREBOY (red), the second is WATERGIRL (blue).",
                "Fireboy dies in water, Watergirl dies in lava. Gems give bonus points.",
                "Buttons open doors only while somebody stands on them - one player alone cannot finish.",
                "Both players must stand in their own exit door at the same time.",
                "Controls: Arrow keys or A / D to move, Up / W / Space to jump."
        };
        for (String line : help) {
            box.add(centered(label(line, 16, Font.PLAIN, new Color(210, 205, 215))));
            box.add(Box.createVerticalStrut(3));
        }

        bg.add(box);
        return bg;
    }

    private void addRow(JPanel form, int row, String text, JTextField field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(6, 10, 6, 10);

        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        form.add(label(text, 20, Font.PLAIN, Color.WHITE), c);

        field.setFont(new Font("Arial", Font.PLAIN, 16));
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        form.add(field, c);
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", style, size));
        l.setForeground(color);
        return l;
    }

    private static JComponent centered(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    // ---------- Connexion ----------

    private void connect() {
        String host = hostField.getText().trim();
        String name = nameField.getText().trim();
        int port;

        if (host.isEmpty()) {
            statusLabel.setText("Please enter the server address.");
            return;
        }
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("The port must be a number.");
            return;
        }

        statusLabel.setForeground(Color.WHITE);
        statusLabel.setText("Connecting...");
        statusLabel.paintImmediately(statusLabel.getVisibleRect());

        try {
            final GamePanel panel = new GamePanel(host, port, name);

            getContentPane().removeAll();
            getRootPane().setDefaultButton(null);
            add(panel);
            pack();
            setLocationRelativeTo(null);
            revalidate();
            repaint();
            SwingUtilities.invokeLater(panel::requestFocusInWindow);
        } catch (IOException | RuntimeException e) {
            statusLabel.setForeground(new Color(255, 120, 120));
            statusLabel.setText("Connection failed: " + e.getMessage());
        }
>>>>>>> server_only
    }
}