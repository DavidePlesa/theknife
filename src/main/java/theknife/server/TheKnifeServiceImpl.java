package theknife.server;

import theknife.common.*;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class TheKnifeServiceImpl implements TheKnifeService {

    private DBManager dbManager;

    public static void main(String[] args) {
        try {
            TheKnifeServiceFactoryImpl factory = new TheKnifeServiceFactoryImpl();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("TheKnifeFactory", factory);
            System.out.println("Server TheKnife avviato sulla porta 1099.");
        } catch (Exception e) {
            System.err.println("Errore nell'avvio del server RMI:");
            e.printStackTrace();
        }
    }
}