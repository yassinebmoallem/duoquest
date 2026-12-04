package game;

import java.util.ArrayList;
import java.util.List;

public class LevelMap {
    public static final char WALL = '#';
    public static final char EMPTY = '.';
    public static final char LAVA = 'L';
    public static final char WATER = 'W';
    public static final char POISON = 'P';   // tue les deux joueurs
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
            "#.......................####.#",
            "#........*...................#",
            "#......#####.................#",
            "#....................####....#",
            "#..1.......................2.#",
            "#.###....................#####",
            "#............................#",
            "#............................#",
            "#..........A.........B.......#",
            "#........#####.....#####.....#",
            "#............................#",
            "#............................#",
            "#w..LL.........WW........PP.Y#",
            "##############################"
    };

    private final int cols;
    private final int rows;
    private final char[][] tiles;
    private final List<int[]> gemTiles = new ArrayList<>();
    private final List<int[]> buttonTiles = new ArrayList<>();
    private final List<int[]> doorTiles = new ArrayList<>();
    private final List<int[]> poisonTiles = new ArrayList<>();
    private final int[][] spawns = new int[2][];
    private final int[][] exits = new int[2][];

    public LevelMap() {
        this.rows = LAYOUT.length;
        this.cols = LAYOUT[0].length();
        this.tiles = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            if (LAYOUT[r].length() != cols) {
                throw new IllegalStateException("Bad row length at row " + r);
            }
            for (int c = 0; c < cols; c++) {
                char t = LAYOUT[r].charAt(c);
                tiles[r][c] = t;
                switch (t) {
                    case '*': gemTiles.add(new int[]{c, r}); break;
                    case '1': buttonTiles.add(new int[]{c, r, 0}); break;
                    case '2': buttonTiles.add(new int[]{c, r, 1}); break;
                    case 'A': doorTiles.add(new int[]{c, r, 0}); break;
                    case 'B': doorTiles.add(new int[]{c, r, 1}); break;
                    case 'X': exits[0] = new int[]{c, r}; break;
                    case 'Y': exits[1] = new int[]{c, r}; break;
                    case 'f': spawns[0] = new int[]{c, r}; break;
                    case 'w': spawns[1] = new int[]{c, r}; break;
                    case 'P': poisonTiles.add(new int[]{c, r}); break;
                    default: break;
                }
            }
        }
    }

    public int getCols() { return cols; }
    public int getRows() { return rows; }

    public char getTile(int c, int r) {
        return (c >= 0 && r >= 0 && c < cols && r < rows) ? tiles[r][c] : '#';
    }

    public boolean isSolid(int c, int r, boolean[] doors) {
        char t = getTile(c, r);
        if (t == '#') return true;
        if (t == 'A') return !doors[0];
        if (t == 'B') return !doors[1];
        return false;
    }

    public static int doorId(char t) { return t == 'A' ? 0 : (t == 'B' ? 1 : -1); }
    public List<int[]> getGemTiles() { return gemTiles; }
    public List<int[]> getButtonTiles() { return buttonTiles; }
    public List<int[]> getDoorTiles() { return doorTiles; }
    public List<int[]> getPoisonTiles() { return poisonTiles; }
    public int[] getSpawn(int slot) { return spawns[slot]; }
    public int[] getExit(int slot) { return exits[slot]; }
}