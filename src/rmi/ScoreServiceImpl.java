package rmi;

import game.Constants;

import java.net.InetAddress;
import java.nio.file.Paths;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;


public class ScoreServiceImpl extends UnicastRemoteObject implements ScoreService {

    private static final long serialVersionUID = 1L;


    private static ScoreServiceImpl instance;

    private final transient ScoreStore store = new ScoreStore(Paths.get(Constants.SCORES_FILE));

    public ScoreServiceImpl() throws RemoteException {
        super(Constants.RMI_OBJECT_PORT);
    }

    @Override
    public boolean validateLevelCompletion(int levelId, long elapsedMillis,
                                           int gemsCollected, int totalGems, int deaths)
            throws RemoteException {
        log("validateLevelCompletion(level=" + levelId + ", time=" + elapsedMillis
                + " ms, gems=" + gemsCollected + "/" + totalGems + ", deaths=" + deaths + ")");
        boolean valid = levelId == Constants.LEVEL_ID
                && elapsedMillis >= Constants.MIN_VALID_TIME_MS
                && gemsCollected >= 0 && gemsCollected <= totalGems
                && deaths >= 0;
        log("  -> " + (valid ? "VALID" : "REJECTED"));
        return valid;
    }

    @Override
    public int calculateScore(long elapsedMillis, int gemsCollected, int deaths)
            throws RemoteException {
        long seconds = elapsedMillis / 1000;
        long score = Constants.BASE_SCORE
                + (long) gemsCollected * Constants.GEM_BONUS
                - (long) deaths * Constants.DEATH_PENALTY
                - seconds * Constants.TIME_PENALTY_PER_SECOND;
        int result = (int) Math.max(0, score);
        log("calculateScore(time=" + elapsedMillis + " ms, gems=" + gemsCollected
                + ", deaths=" + deaths + ") -> " + result);
        return result;
    }

    @Override
    public String getRank(int score) throws RemoteException {
        if (score >= Constants.RANK_GOLD_SCORE) {
            return "GOLD";
        }
        if (score >= Constants.RANK_SILVER_SCORE) {
            return "SILVER";
        }
        if (score >= Constants.RANK_BRONZE_SCORE) {
            return "BRONZE";
        }
        return "ROOKIE";
    }

    @Override
    public String getServiceHost() throws RemoteException {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown-host";
        }
    }

    @Override
    public void submitScore(String teamName, int score, String rank) throws RemoteException {
        if (score < 0 || score > Constants.MAX_VALID_SCORE) {
            log("submitScore REJECTED (score out of range: " + score + ")");
            return;
        }
        store.add(teamName, score, rank);
        log("submitScore(" + teamName + ", " + score + ", " + rank + ") saved");
    }

    @Override
    public String[] getTopScores(int limit) throws RemoteException {
        return store.top(limit);
    }

    private static void log(String text) {
        System.out.println("[RMI-SERVICE] " + text);
    }


    public static synchronized Registry startRegistry() throws RemoteException {
        Registry registry;
        try {
            registry = LocateRegistry.createRegistry(Constants.RMI_PORT);
        } catch (RemoteException alreadyRunning) {
            registry = LocateRegistry.getRegistry(Constants.RMI_PORT);
        }
        if (instance == null) {
            instance = new ScoreServiceImpl();
        }
        registry.rebind(Constants.RMI_SERVICE_NAME, instance);
        log("ScoreService bound as '" + Constants.RMI_SERVICE_NAME
                + "' on registry port " + Constants.RMI_PORT
                + " (service port " + Constants.RMI_OBJECT_PORT + ")");
        return registry;
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            System.setProperty("java.rmi.server.hostname", args[0]);
        }
        try {
            startRegistry();
            log("Waiting for remote calls... (Ctrl+C to stop)");
        } catch (RemoteException e) {
            System.err.println("Could not start the RMI service: " + e.getMessage());
            System.exit(1);
        }
    }
}