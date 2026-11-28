package ai;

import game.Constants;
import network.ClientConnection;
import network.Message;

public class BotClient implements ClientConnection.Listener {
    private final ClientConnection connection;
    private volatile Message lastState;
    private volatile boolean running = true;
    private long lastJumpTime = 0;

    public BotClient(String host, int port) {
        this.connection = new ClientConnection(this);
        try {
            System.out.println("[BOT] Tentative de connexion à " + host + ":" + port + "...");
            ClientConnection.Welcome welcome = connection.connect(host, port, "Bot_IA");
            System.out.println("[BOT] Connecté avec succès en tant que : " + Constants.ROLE_NAMES[welcome.role]);
            connection.start();
            startAILoop();
        } catch (Exception e) {
            System.err.println("[BOT] Échec de connexion : " + e.getMessage());
        }
    }

    private void startAILoop() {
        new Thread(() -> {
            while (running && connection.isConnected()) {
                try {
                    Thread.sleep(1000 / Constants.SERVER_FPS); // Sync à 60 FPS

                    Message state = lastState;
                    if (state != null && state.phase == Message.Phase.PLAYING) {

                        connection.send(Message.input(Message.Type.MOVE_RIGHT, true));


                        long now = System.currentTimeMillis();
                        if (now - lastJumpTime > 1200) {
                            connection.send(Message.input(Message.Type.JUMP, true));
                            Thread.sleep(80); // Maintenir le saut brièvement
                            connection.send(Message.input(Message.Type.JUMP, false));
                            lastJumpTime = now;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "Bot-AI-Thread").start();
    }

    @Override
    public void onState(Message state) {
        this.lastState = state;
    }

    @Override
    public void onConnectionLost(String reason) {
        System.out.println("[BOT] Déconnecté : " + reason);
        running = false;
    }

    public static void main(String[] args) {
        new BotClient(Constants.DEFAULT_HOST, Constants.DEFAULT_PORT);
    }
}