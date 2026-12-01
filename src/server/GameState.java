package server;

import game.Constants;
import game.Level;
import game.Player;
import network.Message;
import network.Message.Phase;

import java.util.List;

public class GameState {

    public static class ScoreRequest {
        public final int gameId;
        public final String teamName;
        public final long elapsedMillis;
        public final int gems;
        public final int totalGems;
        public final int deaths;

        ScoreRequest(int gameId, String teamName, long elapsedMillis, int gems, int totalGems, int deaths) {
            this.gameId = gameId;
            this.teamName = teamName;
            this.elapsedMillis = elapsedMillis;
            this.gems = gems;
            this.totalGems = totalGems;
            this.deaths = deaths;
        }
    }

    private final Level level = new Level();
    private final Player[] players = new Player[Constants.PLAYER_COUNT];

    private final boolean[] left = new boolean[Constants.PLAYER_COUNT];
    private final boolean[] right = new boolean[Constants.PLAYER_COUNT];
    private final boolean[] jump = new boolean[Constants.PLAYER_COUNT];

    private final boolean[] buttons = new boolean[Constants.NUM_BUTTONS];
    private final boolean[] doors = new boolean[Constants.NUM_DOORS];
    private final boolean[] gems;

    private Phase phase = Phase.WAITING;
    private long ticks;
    private int deaths;
    private int deadTimer;
    private String banner = "Waiting for players...";

    private int gameId;
    private int score = -1;
    private String rank = "";
    private String scoreInfo = "";
    private String leaderboard = "";
    private ScoreRequest pendingRequest;

    public GameState() {
        gems = new boolean[level.getGemTiles().size()];

        for (int i = 0; i < Constants.PLAYER_COUNT; i++) {
            players[i] = new Player(i, Constants.ROLE_NAMES[i]);
        }

        resetRound();
    }

    public synchronized void setConnected(int slot, boolean connected, String name) {
        players[slot].connected = connected;

        if (name != null) {
            players[slot].name = name;
        }

        left[slot] = false;
        right[slot] = false;
        jump[slot] = false;
    }

    public synchronized void handleInput(int slot, Message.Type type, boolean pressed) {
        switch (type) {
            case MOVE_LEFT:
                left[slot] = pressed;
                break;
            case MOVE_RIGHT:
                right[slot] = pressed;
                break;
            case JUMP:
                jump[slot] = pressed;
                break;
            default:
                break;
        }
    }

    public synchronized void requestRestart() {
        if (phase == Phase.WON && bothConnected()) {
            startNewGame();
        }
    }

    public synchronized void update() {
        if (phase != Phase.WAITING && !bothConnected()) {
            phase = Phase.WAITING;
            banner = "A player left - waiting for players...";
            invalidateScore();
            resetRound();
            return;
        }

        switch (phase) {
            case WAITING:
                if (bothConnected()) {
                    startNewGame();
                }
                break;
            case PLAYING:
                updatePlaying();
                break;
            case DEAD:
                if (--deadTimer <= 0) {
                    resetRound();
                    banner = "";
                    phase = Phase.PLAYING;
                }
                break;
            case WON:
            default:
                break;
        }
    }

    private void updatePlaying() {
        ticks++;
        updateButtonsAndDoors();

        for (int slot = 0; slot < Constants.PLAYER_COUNT; slot++) {
            movePlayer(players[slot], left[slot], right[slot], jump[slot]);
        }

        updateButtonsAndDoors();
        collectGems();

        for (int slot = 0; slot < Constants.PLAYER_COUNT; slot++) {
            if (touchesHazard(slot, players[slot])) {
                players[slot].alive = false;
                deaths++;
                deadTimer = Constants.DEAD_DELAY_TICKS;
                banner = players[slot].roleName() + " died!";
                phase = Phase.DEAD;
                return;
            }
        }

        boolean all = true;

        for (int slot = 0; slot < Constants.PLAYER_COUNT; slot++) {
            players[slot].atExit = isAtExit(slot, players[slot]);
            all &= players[slot].atExit;
        }

        // ✅ NOUVEAU : Vérifie que tous les gems sont collectés
        if (all) {
            boolean allGemsCollected = true;
            for (boolean g : gems) {
                if (!g) {
                    allGemsCollected = false;
                    break;
                }
            }

            if (allGemsCollected) {
                phase = Phase.WON;
                banner = "LEVEL COMPLETE!";
                scoreInfo = "Calling the RMI ScoreService...";
                pendingRequest = new ScoreRequest(gameId, teamName(), elapsedMillis(), gemsCollected(),
                        gems.length, deaths);
            } else {
                banner = "Collect all gems first! (" + gemsCollected() + "/" + gems.length + ")";
            }
        }
    }

    void movePlayer(Player p, boolean goLeft, boolean goRight, boolean wantJump) {
        final int tile = Constants.TILE_SIZE;

        double dx = ((goRight ? 1 : 0) - (goLeft ? 1 : 0)) * Constants.MOVE_SPEED;

        if (dx != 0) {
            p.facing = dx > 0 ? 1 : -1;
            p.x += dx;

            if (hitsSolid(p.x, p.y)) {
                if (dx > 0) {
                    int col = (int) Math.floor((p.x + Constants.PLAYER_WIDTH - Constants.EPSILON) / tile);
                    p.x = col * tile - Constants.PLAYER_WIDTH;
                } else {
                    int col = (int) Math.floor(p.x / tile);
                    p.x = (col + 1) * tile;
                }
            }
        }

        if (wantJump && p.onGround) {
            p.vy = Constants.JUMP_VELOCITY;
        }

        p.vy = Math.min(p.vy + Constants.GRAVITY, Constants.MAX_FALL_SPEED);
        p.y += p.vy;
        p.onGround = false;

        if (hitsSolid(p.x, p.y)) {
            if (p.vy > 0) {
                int row = (int) Math.floor((p.y + Constants.PLAYER_HEIGHT - Constants.EPSILON) / tile);
                p.y = row * tile - Constants.PLAYER_HEIGHT;
                p.onGround = true;
            } else {
                int row = (int) Math.floor(p.y / tile);
                p.y = (row + 1) * tile;
            }

            p.vy = 0;
        }
    }

    private boolean hitsSolid(double x, double y) {
        final int tile = Constants.TILE_SIZE;

        int c0 = (int) Math.floor(x / tile);
        int c1 = (int) Math.floor((x + Constants.PLAYER_WIDTH - Constants.EPSILON) / tile);
        int r0 = (int) Math.floor(y / tile);
        int r1 = (int) Math.floor((y + Constants.PLAYER_HEIGHT - Constants.EPSILON) / tile);

        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                if (level.isSolid(c, r, doors)) {
                    return true;
                }
            }
        }

        return false;
    }

    // ✅ MODIFIÉ : Poison tue les deux joueurs
    boolean touchesHazard(int slot, Player p) {
        final int tile = Constants.TILE_SIZE;
        char lethal = slot == Constants.ROLE_FIREBOY ? Level.WATER : Level.LAVA;

        int c0 = (int) Math.floor(p.x / tile);
        int c1 = (int) Math.floor((p.x + Constants.PLAYER_WIDTH - Constants.EPSILON) / tile);
        int r0 = (int) Math.floor(p.y / tile);
        int r1 = (int) Math.floor((p.y + Constants.PLAYER_HEIGHT - Constants.EPSILON) / tile);

        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                char t = level.getTile(c, r);

                // ✅ Poison tue les deux joueurs
                if (t == Level.POISON) {
                    double top = r * tile + Constants.HAZARD_TOP_INSET;
                    if (overlap(p.x, p.y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT,
                            c * tile, top, tile, tile - Constants.HAZARD_TOP_INSET)) {
                        return true;
                    }
                }

                // Eau/Lave selon le rôle
                if (t == lethal) {
                    double top = r * tile + Constants.HAZARD_TOP_INSET;
                    if (overlap(p.x, p.y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT,
                            c * tile, top, tile, tile - Constants.HAZARD_TOP_INSET)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean isAtExit(int slot, Player p) {
        int[] exit = level.getExit(slot);

        int col = (int) Math.floor((p.x + Constants.PLAYER_WIDTH / 2.0) / Constants.TILE_SIZE);
        int row = (int) Math.floor((p.y + Constants.PLAYER_HEIGHT / 2.0) / Constants.TILE_SIZE);

        return col == exit[0] && row == exit[1];
    }

    private void updateButtonsAndDoors() {
        final int tile = Constants.TILE_SIZE;

        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = false;
        }

        for (int[] b : level.getButtonTiles()) {
            double zoneTop = (b[1] + 1) * tile - Constants.BUTTON_HEIGHT;

            for (Player p : players) {
                if (overlap(p.x, p.y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT,
                        b[0] * tile, zoneTop, tile, Constants.BUTTON_HEIGHT)) {
                    buttons[b[2]] = true;
                }
            }
        }

        for (int id = 0; id < doors.length; id++) {
            doors[id] = buttons[id];
        }

        for (int[] d : level.getDoorTiles()) {
            for (Player p : players) {
                if (overlap(p.x, p.y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT,
                        d[0] * tile, d[1] * tile, tile, tile)) {
                    doors[d[2]] = true;
                }
            }
        }
    }

    private void collectGems() {
        final int tile = Constants.TILE_SIZE;
        List<int[]> tiles = level.getGemTiles();

        for (int i = 0; i < gems.length; i++) {
            if (gems[i]) {
                continue;
            }

            double gx = tiles.get(i)[0] * tile + (tile - Constants.GEM_SIZE) / 2.0;
            double gy = tiles.get(i)[1] * tile + (tile - Constants.GEM_SIZE) / 2.0;

            for (Player p : players) {
                if (overlap(p.x, p.y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT,
                        gx, gy, Constants.GEM_SIZE, Constants.GEM_SIZE)) {
                    gems[i] = true;
                }
            }
        }
    }

    private static boolean overlap(double ax, double ay, double aw, double ah,
                                   double bx, double by, double bw, double bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    private boolean bothConnected() {
        return players[0].connected && players[1].connected;
    }

    private void startNewGame() {
        deaths = 0;
        ticks = 0;
        invalidateScore();
        resetRound();
        banner = "";
        phase = Phase.PLAYING;
    }

    private void invalidateScore() {
        gameId++;
        score = -1;
        rank = "";
        scoreInfo = "";
        leaderboard = "";
        pendingRequest = null;
    }

    private void resetRound() {
        final int tile = Constants.TILE_SIZE;

        for (int i = 0; i < gems.length; i++) {
            gems[i] = false;
        }

        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = false;
        }

        for (int i = 0; i < doors.length; i++) {
            doors[i] = false;
        }

        for (int slot = 0; slot < Constants.PLAYER_COUNT; slot++) {
            Player p = players[slot];
            int[] spawn = level.getSpawn(slot);

            p.x = spawn[0] * tile + (tile - Constants.PLAYER_WIDTH) / 2.0;
            p.y = (spawn[1] + 1) * tile - Constants.PLAYER_HEIGHT;
            p.vy = 0;
            p.onGround = false;
            p.alive = true;
            p.atExit = false;
            p.facing = 1;
        }
    }

    private long elapsedMillis() {
        return ticks * 1000L / Constants.SERVER_FPS;
    }

    private int gemsCollected() {
        int n = 0;

        for (boolean g : gems) {
            if (g) {
                n++;
            }
        }

        return n;
    }

    private String teamName() {
        return players[0].name + " & " + players[1].name;
    }

    public synchronized ScoreRequest pollScoreRequest() {
        ScoreRequest r = pendingRequest;
        pendingRequest = null;
        return r;
    }

    public synchronized void setScoreResult(int forGameId, int score, String rank, String info,
                                            String leaderboard) {
        if (forGameId != gameId || phase != Phase.WON) {
            return;
        }

        this.score = score;
        this.rank = rank;
        this.scoreInfo = info;
        this.leaderboard = leaderboard == null ? "" : leaderboard;
    }

    public synchronized Message snapshot() {
        Message m = Message.state();
        m.players = new Player[]{players[0].copy(), players[1].copy()};
        m.buttons = buttons.clone();
        m.doors = doors.clone();
        m.gems = gems.clone();
        m.phase = phase;
        m.elapsedMillis = elapsedMillis();
        m.gemsCollected = gemsCollected();
        m.totalGems = gems.length;
        m.deaths = deaths;
        m.banner = banner;
        m.score = score;
        m.rank = rank;
        m.scoreInfo = scoreInfo;
        m.leaderboard = leaderboard;
        return m;
    }

    public Level getLevel() {
        return level;
    }
}