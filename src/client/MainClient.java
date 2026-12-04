package client;

import network.Constants;

import javax.swing.SwingUtilities;

public class MainClient {

    public static void main(String[] args) {
        final String host = args.length > 0 ? args[0] : Constants.DEFAULT_HOST;
        SwingUtilities.invokeLater(() -> new GameWindow(host).setVisible(true));
    }
}