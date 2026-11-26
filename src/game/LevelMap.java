package game;


public class LevelMap {

    public static final int TILE = 40;

    // Légende : '#' mur | '.' vide | 'L' lave | 'E' eau | 'V' violet | 'G' gemme
    private static final String[] LIGNES = {
            "######################",
            "#....................#",
            "#....................#",
            "#..........#.........#",
            "#..........#.........#",
            "#..........V......G..#",
            "#.....G....#.....###.#",
            "#....###...#.........#",
            "#..G.......#.........#",
            "#.##.......#......##.#",
            "#..........#.........#",
            "#..G....G..#...G..G..#",
            "#..........#.........#",
            "F.A.LL.EE..#..LL.EE..#",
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
}