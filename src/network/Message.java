package network;

import java.io.Serializable;

public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Type { HELLO, WELCOME, FULL, ROLE_TAKEN, MOVE_LEFT, MOVE_RIGHT, JUMP, RESTART, PING, STATE }

    public enum Phase { WAITING, PLAYING, DEAD, WON }

    public final Type type;
    public boolean pressed;
    public String text;
    public int role;

    public PlayerState[] players;
    public boolean[] buttons;
    public boolean[] doors;
    public boolean[] gems;
    public Phase phase;
    public long elapsedMillis;
    public int gemsCollected;
    public int totalGems;
    public int deaths;
    public String banner = "";
    public int score = -1;
    public String rank = "";
    public String scoreInfo = "";
    public String leaderboard = "";

    private Message(Type type) {
        this.type = type;
    }

    public static Message hello(String name) { return hello(name, -1); }

    public static Message hello(String name, int requestedRole) {
        Message m = new Message(Type.HELLO);
        m.text = name;
        m.role = requestedRole;
        return m;
    }

    public static Message welcome(int role, String name) {
        Message m = new Message(Type.WELCOME);
        m.role = role;
        m.text = name;
        return m;
    }

    public static Message full() {
        return new Message(Type.FULL);
    }

    public static Message roleTaken(int role) {
        Message m = new Message(Type.ROLE_TAKEN);
        m.role = role;
        return m;
    }

    public static Message input(Type type, boolean pressed) {
        Message m = new Message(type);
        m.pressed = pressed;
        return m;
    }

    public static Message restart() {
        return new Message(Type.RESTART);
    }

    public static Message ping() {
        return new Message(Type.PING);
    }

    public static Message state() {
        return new Message(Type.STATE);
    }
}
