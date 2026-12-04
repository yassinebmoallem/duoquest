package network;

import java.io.Serializable;

public class PlayerState implements Serializable {

    private static final long serialVersionUID = 1L;

    public final int role;          // 0 = Fireboy, 1 = Watergirl
    public String name;
    public double x, y, vy;
    public int facing = 1;
    public boolean onGround;
    public boolean alive = true;
    public boolean atExit;
    public boolean connected;

    public PlayerState(int role, String name) {
        this.role = role;
        this.name = name;
    }

    public String roleName() {
        return role == 0 ? "Fireboy" : "Watergirl";
    }

    public PlayerState copy() {
        PlayerState p = new PlayerState(role, name);
        p.x = x;
        p.y = y;
        p.vy = vy;
        p.facing = facing;
        p.onGround = onGround;
        p.alive = alive;
        p.atExit = atExit;
        p.connected = connected;
        return p;
    }
}