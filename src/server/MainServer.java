package server;

import network.Constants;
import rmi.ScoreServiceImpl;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

public class MainServer {

    public static void main(String[] args) {
        String rmiHost = "localhost";
        try {
            if (args.length == 0) {
                ScoreServiceImpl.startRegistry();
            } else {
                rmiHost = args[0];
            }
            GameServer server = new GameServer(Constants.DEFAULT_PORT, rmiHost);
            server.start();
            printAddresses();
        } catch (Exception e) {
            System.err.println("Could not start the server: " + e.getMessage());
            System.exit(1);
        }
    }
    private static void printAddresses() {
        System.out.println("[SERVER] Clients can connect to:");
        try {
            for (NetworkInterface nif : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nif.isUp() || nif.isLoopback()) {
                    continue;
                }
                for (InetAddress addr : Collections.list(nif.getInetAddresses())) {
                    if (addr instanceof Inet4Address) {
                        System.out.println("[SERVER]    " + addr.getHostAddress()
                                + ":" + Constants.DEFAULT_PORT + "   (" + nif.getDisplayName() + ")");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("[SERVER]    (could not list network interfaces)");
        }
    }
}