package game;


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
}