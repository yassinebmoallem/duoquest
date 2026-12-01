package client;

import network.Message;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;


public class InputHandler extends KeyAdapter {

    private final GameClient client;
    private boolean left;
    private boolean right;
    private boolean jump;

    public InputHandler(GameClient client) {
        this.client = client;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        handle(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        handle(e.getKeyCode(), false);
    }

    private void handle(int key, boolean down) {
        switch (key) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                if (left != down) {
                    left = down;
                    client.send(Message.input(Message.Type.MOVE_LEFT, down));
                }
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                if (right != down) {
                    right = down;
                    client.send(Message.input(Message.Type.MOVE_RIGHT, down));
                }
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
            case KeyEvent.VK_SPACE:
                if (jump != down) {
                    jump = down;
                    client.send(Message.input(Message.Type.JUMP, down));
                }
                break;
            case KeyEvent.VK_ENTER:
                if (down) {
                    client.send(Message.restart());
                }
                break;
            case KeyEvent.VK_ESCAPE:
                if (down) {
                    client.returnToMenu();
                }
                break;
            default:
                break;
        }
    }
    public FocusAdapter focusReleaser() {
        return new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (left) {
                    left = false;
                    client.send(Message.input(Message.Type.MOVE_LEFT, false));
                }
                if (right) {
                    right = false;
                    client.send(Message.input(Message.Type.MOVE_RIGHT, false));
                }
                if (jump) {
                    jump = false;
                    client.send(Message.input(Message.Type.JUMP, false));
                }
            }
        };
    }
}
