package ai;

import game.Player;
import network.Message;

public class BotBrain {
    private int myRole = -1;
    private boolean lastJumpState = false;
    private int tickCounter = 0;

    public void updateState(Message state) {
        if (state.players == null || state.phase != Message.Phase.PLAYING) return;
        if (myRole == -1) {
            for (Player p : state.players) {
                if (p.connected && p.name.equals("Bot")) { // Le serveur assigne le nom
                    myRole = p.role;
                    break;
                }
            }
        }
        if (myRole == -1) return;

        Player me = state.players[myRole];
        tickCounter++;
    }

    public boolean shouldMoveLeft(Message state) { return false; }

    public boolean shouldMoveRight(Message state) {
        // Logique simple : aller vers la droite
        return true;
    }

    public boolean shouldJump(Message state) {
        return (tickCounter % 40 == 0);
    }
}