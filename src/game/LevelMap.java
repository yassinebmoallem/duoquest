package game;

<<<<<<< HEAD

public class LevelMap {

    public static final int TILE = 40;

    // Légende : '#' mur | '.' vide | 'L' lave | 'E' eau | 'V' violet | 'G' gemme
    //           'F' départ Fireboy | 'A' départ Watergirl
    //           'f' porte de sortie Fireboy | 'a' porte de sortie Watergirl
    private static final String[] LIGNES = {
            "######################",
            "#....................#",
            "#....................#",
            "#....................#",
            "#.....G........G.f.a.#",
            "#...########..########",
            "#..........#.........#",
            "#.G........#G........#",
            "####.......###.......#",
            "#..........#.........#",
            "#....G.....#...G.....#",
            "#...###....#..###....#",
            "#......G...#.......G.#",
            "#FA..LL.EE.#..LL.EE..#",
            "######################",
    };

    private final char[][] grille;

    public LevelMap() {
        grille = new char[LIGNES.length][];
        for (int i = 0; i < LIGNES.length; i++) {
            grille[i] = LIGNES[i].toCharArray();
        }
    }

    public int rows() { return grille.length; }
    public int cols() { return grille[0].length; }

    public char at(int tx, int ty) {
        if (tx < 0 || ty < 0 || tx >= cols() || ty >= rows()) return '#';
        return grille[ty][tx];
    }

    public boolean isSolid(int tx, int ty) {
        return at(tx, ty) == '#';
    }

    public void prendreGemme(int tx, int ty) {
        if (at(tx, ty) == 'G') grille[ty][tx] = '.';
    }

    public int[] depart(char symbole) {
        for (int ty = 0; ty < rows(); ty++) {
            for (int tx = 0; tx < cols(); tx++) {
                if (grille[ty][tx] == symbole) {
                    return new int[] { tx * TILE + 4, ty * TILE + TILE - 32 - 1 };
                }
            }
        }
        return new int[] { TILE + 4, TILE };
    }
=======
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
>>>>>>> server_only
}