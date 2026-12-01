package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;


public interface ScoreService extends Remote {

    boolean validateLevelCompletion(int levelId, long elapsedMillis,
                                    int gemsCollected, int totalGems, int deaths)
            throws RemoteException;

    int calculateScore(long elapsedMillis, int gemsCollected, int deaths)
            throws RemoteException;

    String getRank(int score) throws RemoteException;


    String getServiceHost() throws RemoteException;

    void submitScore(String teamName, int score, String rank) throws RemoteException;

    String[] getTopScores(int limit) throws RemoteException;
}