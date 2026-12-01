package game;

import java.io.Serializable;

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    public final int role;
    public String name;
    public boolean connected;
    public double x;
    public double y;
    public double vy;
    public int facing = 1;
    public boolean onGround;
    public boolean alive = true;
    public boolean atExit;

    public Player(int var1, String var2) {
        this.role = var1;
        this.name = var2;
    }

    public Player copy() {
        Player var1 = new Player(this.role, this.name);
        var1.connected = this.connected;
        var1.x = this.x;
        var1.y = this.y;
        var1.vy = this.vy;
        var1.facing = this.facing;
        var1.onGround = this.onGround;
        var1.alive = this.alive;
        var1.atExit = this.atExit;
        return var1;
    }

    public boolean isFireboy() {
        return this.role == 0;
    }

    public String roleName() {
        return Constants.ROLE_NAMES[this.role];
    }
}
