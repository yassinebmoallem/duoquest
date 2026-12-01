package game;

import java.util.ArrayList;
import java.util.List;

public class Level {
    public static final char WALL = '#';
    public static final char EMPTY = '.';
    public static final char LAVA = 'L';
    public static final char WATER = 'W';
    public static final char POISON = 'P';  // ✅ NOUVEAU : tue les deux joueurs
    public static final char BUTTON_1 = '1';
    public static final char BUTTON_2 = '2';
    public static final char DOOR_1 = 'A';
    public static final char DOOR_2 = 'B';
    public static final char EXIT_FIRE = 'X';
    public static final char EXIT_WATER = 'Y';
    public static final char GEM = '*';
    public static final char SPAWN_FIRE = 'f';
    public static final char SPAWN_WATER = 'w';

    private static final String[] LAYOUT = new String[]{
            "##############################",
            "#f.........................X.#",
            "#............................#",
            "#........*...................#",
            "#......#####.................#",
            "#............................#",
            "#..1.......................2.#",
            "#.###.....................###.",
            "#............................#",
            "#............................#",
            "#..........A.........B.......#",
            "#........#####.....#####.....#",
            "#............................#",
            "#............................#",
            "#w..........................Y#",
            "##############################"
    };

    private final int cols;
    private final int rows;
    private final char[][] tiles;
    private final List<int[]> gemTiles = new ArrayList<>();
    private final List<int[]> buttonTiles = new ArrayList<>();
    private final List<int[]> doorTiles = new ArrayList<>();
    private final List<int[]> poisonTiles = new ArrayList<>();  // ✅ NOUVEAU
    private final int[][] spawns = new int[2][];
    private final int[][] exits = new int[2][];

    public Level() {
        this.rows = LAYOUT.length;
        this.cols = LAYOUT[0].length();
        if (this.rows == 16 && this.cols == 30) {
            this.tiles = new char[this.rows][this.cols];
            for (int r = 0; r < this.rows; ++r) {
                if (LAYOUT[r].length() != this.cols) {
                    throw new IllegalStateException("Bad row length at row " + r);
                }
                for (int c = 0; c < this.cols; ++c) {
                    char t = LAYOUT[r].charAt(c);
                    this.tiles[r][c] = t;
                    switch (t) {
                        case '*': this.gemTiles.add(new int[]{c, r}); break;
                        case '1': this.buttonTiles.add(new int[]{c, r, 0}); break;
                        case '2': this.buttonTiles.add(new int[]{c, r, 1}); break;
                        case 'A': this.doorTiles.add(new int[]{c, r, 0}); break;
                        case 'B': this.doorTiles.add(new int[]{c, r, 1}); break;
                        case 'X': this.exits[0] = new int[]{c, r}; break;
                        case 'Y': this.exits[1] = new int[]{c, r}; break;
                        case 'f': this.spawns[0] = new int[]{c, r}; break;
                        case 'w': this.spawns[1] = new int[]{c, r}; break;
                        case 'P': this.poisonTiles.add(new int[]{c, r}); break;  // ✅ NOUVEAU
                    }
                }
            }
        } else {
            throw new IllegalStateException("Level size does not match Constants");
        }
    }

    public int getCols() { return this.cols; }
    public int getRows() { return this.rows; }
    public char getTile(int c, int r) {
        return (c >= 0 && r >= 0 && c < this.cols && r < this.rows) ? this.tiles[r][c] : '#';
    }
    public boolean isSolid(int c, int r, boolean[] doors) {
        char t = this.getTile(c, r);
        if (t == '#') return true;
        if (t == 'A') return !doors[0];
        if (t == 'B') return !doors[1];
        return false;
    }
    public static int doorId(char t) { return t == 'A' ? 0 : (t == 'B' ? 1 : -1); }
    public List<int[]> getGemTiles() { return this.gemTiles; }
    public List<int[]> getButtonTiles() { return this.buttonTiles; }
    public List<int[]> getDoorTiles() { return this.doorTiles; }
    public List<int[]> getPoisonTiles() { return this.poisonTiles; }  // ✅ NOUVEAU
    public int[] getSpawn(int slot) { return this.spawns[slot]; }
    public int[] getExit(int slot) { return this.exits[slot]; }
}