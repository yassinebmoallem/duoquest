package game;

<<<<<<< HEAD

public class Player {
    public double x, y;
    public double vx, vy;        // vitesse horizontale et verticale
    public final int w = 32;
    public final int h = 32;
    public boolean onGround;
    public final boolean estFire;

    public Player(double x, double y, boolean estFire) {
        this.x = x; this.y = y;
        this.estFire = estFire;
=======
import java.io.Serializable;

public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    public final int role;          // 0 = Fireboy, 1 = Watergirl
    public String name;
    public double x, y, vy;
    public int facing = 1;
    public boolean onGround;
    public boolean alive = true;
    public boolean atExit;
    public boolean connected;

    public Player(int role, String name) {
        this.role = role;
        this.name = name;
    }

    public String roleName() {
        return role == 0 ? "Fireboy" : "Watergirl";
    }

    public Player copy() {
        Player p = new Player(role, name);
        p.x = x;
        p.y = y;
        p.vy = vy;
        p.facing = facing;
        p.onGround = onGround;
        p.alive = alive;
        p.atExit = atExit;
        p.connected = connected;
        return p;
>>>>>>> server_only
    }
}