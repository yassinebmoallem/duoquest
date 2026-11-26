package game;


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
    }
}