package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LevelMap {
    public static final int TILE = 40;
    public static final char WALL = '#';
    public static final char EMPTY = '.';
    public static final char LAVA = 'L';
    public static final char WATER = 'E';
    public static final char POISON = 'V';
    public static final char BUTTON_1 = '1';
    public static final char BUTTON_2 = '2';
    public static final char DOOR_1 = 'D';
    public static final char DOOR_2 = 'C';
    public static final char EXIT_FIRE = 'f';
    public static final char EXIT_WATER = 'a';
    public static final char GEM = 'G';
    public static final char SPAWN_FIRE = 'F';
    public static final char SPAWN_WATER = 'A';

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
            "######################"
    };

    private final char[][] tiles;
    private final List<int[]> gems = new ArrayList<>();
    private final List<int[]> buttons = new ArrayList<>();
    private final List<int[]> doors = new ArrayList<>();
    private final int[][] spawns = new int[2][];
    private final int[][] exits = new int[2][];

    public LevelMap() {
        int cols = LIGNES[0].length();
        tiles = new char[LIGNES.length][cols];
        for (int row = 0; row < LIGNES.length; row++) {
            if (LIGNES[row].length() != cols) {
                throw new IllegalStateException("Invalid level row length: " + row);
            }
            for (int col = 0; col < cols; col++) {
                char tile = LIGNES[row].charAt(col);
                tiles[row][col] = tile;
                switch (tile) {
                    case GEM: gems.add(new int[]{col, row}); break;
                    case BUTTON_1: buttons.add(new int[]{col, row, 0}); break;
                    case BUTTON_2: buttons.add(new int[]{col, row, 1}); break;
                    case DOOR_1: doors.add(new int[]{col, row, 0}); break;
                    case DOOR_2: doors.add(new int[]{col, row, 1}); break;
                    case SPAWN_FIRE: spawns[0] = new int[]{col, row}; break;
                    case SPAWN_WATER: spawns[1] = new int[]{col, row}; break;
                    case EXIT_FIRE: exits[0] = new int[]{col, row}; break;
                    case EXIT_WATER: exits[1] = new int[]{col, row}; break;
                    default: break;
                }
            }
        }
        for (int i = 0; i < 2; i++) {
            if (spawns[i] == null || exits[i] == null) {
                throw new IllegalStateException("Level is missing a spawn or exit for player " + i);
            }
        }
    }

    public int cols() { return tiles[0].length; }
    public int rows() { return tiles.length; }
    public int getCols() { return cols(); }
    public int getRows() { return rows(); }
    public char at(int col, int row) { return getTile(col, row); }

    public char getTile(int col, int row) {
        return col >= 0 && row >= 0 && col < cols() && row < rows() ? tiles[row][col] : WALL;
    }

    public boolean isSolid(int col, int row) { return getTile(col, row) == WALL; }

    public boolean isSolid(int col, int row, boolean[] openDoors) {
        char tile = getTile(col, row);
        if (tile == WALL) return true;
        if (tile == DOOR_1) return openDoors == null || openDoors.length < 1 || !openDoors[0];
        if (tile == DOOR_2) return openDoors == null || openDoors.length < 2 || !openDoors[1];
        return false;
    }

    public List<int[]> getGemTiles() { return Collections.unmodifiableList(gems); }
    public List<int[]> getButtonTiles() { return Collections.unmodifiableList(buttons); }
    public List<int[]> getDoorTiles() { return Collections.unmodifiableList(doors); }
    public int[] getSpawn(int slot) { return spawns[slot].clone(); }
    public int[] getExit(int slot) { return exits[slot].clone(); }

    public int[] depart(char symbol) {
        int slot = symbol == 'F' || symbol == SPAWN_FIRE ? 0 : 1;
        int[] spawn = getSpawn(slot);
        return new int[]{spawn[0] * TILE + 4, spawn[1] * TILE + TILE - 33};
    }
}
