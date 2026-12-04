package client;

import network.Constants;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MainClient {

    public static void main(String[] args) {
        final String requestedHost = args.length > 0 && !args[0].trim().isEmpty()
                ? args[0].trim() : null;
        SwingUtilities.invokeLater(() -> {
            String host = requestedHost;
            if (host == null) {
                host = JOptionPane.showInputDialog(null,
                        "Adresse IP ou nom de l’ordinateur qui héberge le serveur :",
                        Constants.DEFAULT_HOST);
                if (host == null) return;
            }
            host = host.trim();
            if (host.isEmpty()) host = Constants.DEFAULT_HOST;

            String name = args.length > 1 ? args[1].trim()
                    : JOptionPane.showInputDialog(null, "Votre nom de joueur :", "DuoQuest", JOptionPane.QUESTION_MESSAGE);
            if (name == null) return;
            name = name.replaceAll("\\p{Cntrl}", "").trim();
            if (name.isEmpty()) name = "Joueur";
            if (name.length() > Constants.MAX_NAME_LENGTH) name = name.substring(0, Constants.MAX_NAME_LENGTH);

            int requestedRole;
            if (args.length > 2) {
                requestedRole = args[2].equalsIgnoreCase("water")
                        || args[2].equalsIgnoreCase("watergirl") ? Constants.ROLE_WATERGIRL : Constants.ROLE_FIREBOY;
            } else {
                Object[] roles = {"Fireboy", "Watergirl"};
                Object selectedRole = JOptionPane.showInputDialog(null,
                        "Choisissez votre personnage :", "DuoQuest", JOptionPane.QUESTION_MESSAGE,
                        null, roles, roles[0]);
                if (selectedRole == null) return;
                requestedRole = "Watergirl".equals(selectedRole)
                        ? Constants.ROLE_WATERGIRL : Constants.ROLE_FIREBOY;
            }
            new GameWindow(host, name, requestedRole).setVisible(true);
        });
    }
}
