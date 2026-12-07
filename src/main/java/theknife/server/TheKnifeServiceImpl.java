package theknife.server;

import theknife.common.*;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class TheKnifeServiceImpl implements TheKnifeService {

    private DBManager dbManager;
    private UtenteDAO utenteDAO;

    private double[] coordinateGuest;

    private synchronized void setCoordinateGuest(double[] coord) {
        this.coordinateGuest = coord;
    }

    private synchronized double[] getCoordinateGuest() {
        return this.coordinateGuest;
    }

    public TheKnifeServiceImpl() {
        this.dbManager = new DBManager();
        this.utenteDAO = new UtenteDAO(dbManager);
    }

    @Override
    public Utente login(String username, String passwordCifrata) throws RemoteException {
        setCoordinateGuest(null);
        return utenteDAO.autentica(username, passwordCifrata);
    }

     @Override
    public boolean registrazione(String nome, String cognome, String username, String passwordCifrata,
            String luogoDomicilio, String ruolo) throws RemoteException {
        try {
            return utenteDAO.registra(nome, cognome, username, passwordCifrata, luogoDomicilio, ruolo);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

     @Override
    public boolean validaDomicilio(String domicilio) throws RemoteException {
        try {
            return GeoTheKnife.domicilioEsistente(domicilio);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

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