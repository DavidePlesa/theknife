package theknife.server;

import theknife.common.*;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TheKnifeServiceImpl extends UnicastRemoteObject implements TheKnifeService {

    private static final long serialVersionUID = 1L;

    private final UtenteDAO utenteDAO;
    private final RistoranteDAO ristoranteDAO;

    // Condivise da tutti i client: ogni accesso avviene dentro synchronized sulla
    // mappa stessa
    private final Map<String, double[]> coordinateCitta = new HashMap<>();
    private final Map<Integer, double[]> coordinateUtenti = new HashMap<>();

    public TheKnifeServiceImpl() throws RemoteException {
        super();
        DBManager dbManager = new DBManager();
        this.utenteDAO = new UtenteDAO(dbManager);
        this.ristoranteDAO = new RistoranteDAO(dbManager);
    }

    private RemoteException errore(String msg, Exception e) {
        e.printStackTrace();
        return new RemoteException(msg, e);
    }

    @Override
    public Utente login(String username, String passwordCifrata) throws RemoteException {
        try {
            return utenteDAO.autentica(username, passwordCifrata); // null = credenziali errate
        } catch (SQLException e) {
            throw errore("Errore del database durante il login", e);
        }
    }

    @Override
    public boolean registrazione(String nome, String cognome, String username, String passwordCifrata,
            String luogoDomicilio, String ruolo) throws RemoteException {
        try {
            return utenteDAO.registra(nome, cognome, username, passwordCifrata, luogoDomicilio, ruolo);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) { // violazione di unicità: username già usato
                return false;
            }
            throw errore("Errore del database durante la registrazione", e);
        }
    }

    @Override
    public boolean validaDomicilio(String domicilio) throws RemoteException {
        try {
            return GeoTheKnife.domicilioEsistente(domicilio);
        } catch (IOException e) {
            throw errore("Servizio di geolocalizzazione non raggiungibile", e);
        }
    }

    @Override
    public double[] geolocalizza(String indirizzo) throws RemoteException {
        if (indirizzo == null || indirizzo.isBlank()) {
            return null;
        }
        try {
            float[] f = GeoTheKnife.getLatitudineLongitudine(indirizzo);
            return (f == null) ? null : new double[] { f[0], f[1] };
        } catch (IOException e) {
            throw errore("Servizio di geolocalizzazione non raggiungibile", e);
        }
    }

    @Override
    public List<String> elencoCitta() throws RemoteException {
        try {
            return ristoranteDAO.elencoCitta();
        } catch (SQLException e) {
            throw errore("Errore del database", e);
        }
    }

    @Override
    public List<String> elencoCucine() throws RemoteException {
        try {
            return ristoranteDAO.elencoCucine();
        } catch (SQLException e) {
            throw errore("Errore del database", e);
        }
    }

    @Override
    public List<Ristorante> cercaRistorante(String citta, String cucina, Integer fasciaPrezzo, Boolean delivery,
            Boolean prenotazione, Integer stelleMin, Integer idUtente, double[] posizioneGuest,
            Integer raggioKm, int pagina) throws RemoteException {
        try {
            Double lat = null;
            Double lon = null;
            String filtroCitta = null;

            if (citta != null && !citta.isBlank()) {
                double[] coord = coordinatePerCitta(citta);
                if (coord != null) {
                    lat = coord[0];
                    lon = coord[1];
                } else {
                    filtroCitta = citta;
                }
            } else {
                double[] coord = (idUtente != null) ? coordinateDomicilio(idUtente) : posizioneGuest;
                if (coord != null) {
                    lat = coord[0];
                    lon = coord[1];
                }
            }
            return ristoranteDAO.cerca(filtroCitta, cucina, fasciaPrezzo, delivery, prenotazione,
                    stelleMin, lat, lon, raggioKm, pagina);
        } catch (SQLException | IOException e) {
            throw errore("Errore durante la ricerca", e);
        }
    }

    private double[] coordinatePerCitta(String citta) throws IOException {
        String chiave = citta.trim().toLowerCase();
        double[] coord;
        synchronized (coordinateCitta) {
            coord = coordinateCitta.get(chiave);
        }
        if (coord == null) {
            float[] f = GeoTheKnife.getLatitudineLongitudine(citta.trim());
            if (f != null) {
                coord = new double[] { f[0], f[1] };
                synchronized (coordinateCitta) {
                    coordinateCitta.put(chiave, coord);
                }
            }
        }
        return coord;
    }

    private double[] coordinateDomicilio(int idUtente) throws SQLException, IOException {
        double[] coord;
        synchronized (coordinateUtenti) {
            coord = coordinateUtenti.get(idUtente);
        }
        if (coord == null) {
            String indirizzo = utenteDAO.getIndirizzo(idUtente);
            if (indirizzo == null || indirizzo.isBlank()) {
                return null;
            }
            float[] f = GeoTheKnife.getLatitudineLongitudine(indirizzo);
            if (f != null) {
                coord = new double[] { f[0], f[1] };
                synchronized (coordinateUtenti) {
                    coordinateUtenti.put(idUtente, coord);
                }
            }
        }
        return coord;
    }

    public static void main(String[] args) {
        try {
            TheKnifeServiceImpl obj = new TheKnifeServiceImpl();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("TheKnifeService", obj);
            System.out.println("Server TheKnife avviato sulla porta 1099.");
        } catch (Exception e) {
            System.err.println("Errore nell'avvio del server RMI:");
            e.printStackTrace();
        }
    }
}