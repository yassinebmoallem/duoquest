package network;

public final class Constants {

    private Constants() { }

    public static final String DEFAULT_HOST = "localhost";
    public static final int DEFAULT_PORT = 5555;          // TCP game server
    public static final int CONNECT_TIMEOUT_MS = 4000;
    public static final int HANDSHAKE_TIMEOUT_MS = 5000;  // AJOUT
    public static final int READ_TIMEOUT_MS = 10000;      // AJOUT
    public static final int PING_INTERVAL_MS = 2000;      // AJOUT
    public static final int MAX_NAME_LENGTH = 16;         // AJOUT

    public static final int RMI_PORT = 1099;               // RMI registry
    public static final int RMI_OBJECT_PORT = 1100;        // AJOUT
    public static final String RMI_SERVICE_NAME = "ScoreService";
    public static final int RMI_TIMEOUT_MS = 3000;         // AJOUT
    public static final String SCORES_FILE = "scores.txt"; // AJOUT
    public static final int LEADERBOARD_SIZE = 5;          // AJOUT


    public static final int PLAYER_COUNT = 2;
    public static final int ROLE_FIREBOY = 0;
    public static final int ROLE_WATERGIRL = 1;
    public static final String[] ROLE_NAMES = { "Fireboy", "Watergirl" };


    public static final int LEVEL_ID = 1;
    public static final int TILE_SIZE = 40;
    public static final int LEVEL_COLS = 30;
    public static final int LEVEL_ROWS = 16;
    public static final int WINDOW_WIDTH = LEVEL_COLS * TILE_SIZE;
    public static final int WINDOW_HEIGHT = LEVEL_ROWS * TILE_SIZE;
    public static final int NUM_BUTTONS = 2;
    public static final int NUM_DOORS = 2;

    public static final int PLAYER_WIDTH = 26;
    public static final int PLAYER_HEIGHT = 34;
    public static final double MOVE_SPEED = 4.0;
    public static final double GRAVITY = 0.6;
    public static final double JUMP_VELOCITY = -12.0;
    public static final double MAX_FALL_SPEED = 14.0;
    public static final double EPSILON = 0.001;

    public static final int BUTTON_HEIGHT = 10;
    public static final int BUTTON_PRESSED_HEIGHT = 4;
    public static final int HAZARD_TOP_INSET = 10;
    public static final int GEM_SIZE = 16;


    public static final int SERVER_FPS = 60;
    public static final long FRAME_NANOS = 1_000_000_000L / SERVER_FPS;
    public static final int DEAD_DELAY_TICKS = 150;

    public static final int BASE_SCORE = 2000;
    public static final int GEM_BONUS = 200;
    public static final int DEATH_PENALTY = 300;
    public static final int TIME_PENALTY_PER_SECOND = 10;
    public static final long MIN_VALID_TIME_MS = 5000;
    public static final int MAX_VALID_SCORE = 10000;       // AJOUT
    public static final int RANK_GOLD_SCORE = 2800;
    public static final int RANK_SILVER_SCORE = 2000;
    public static final int RANK_BRONZE_SCORE = 1000;
}