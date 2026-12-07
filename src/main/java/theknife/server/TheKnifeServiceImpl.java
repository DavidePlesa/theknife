package theknife.server;

import theknife.common.*;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TheKnifeServiceImpl implements TheKnifeService {

    private DBManager dbManager;
    private UtenteDAO utenteDAO;
    private RistoranteDAO ristoranteDAO;

    final private static Map<String, double[]> coordinateCitta = new HashMap<>();
    final private static Map<Integer, double[]> coordinateUtenti = new HashMap<>();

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
        this.ristoranteDAO = new RistoranteDAO(dbManager);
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

    @Override
    public boolean impostaPosizioneGuest(String indirizzo) throws RemoteException {
        if (indirizzo == null || indirizzo.isBlank()) {
            return false;
        }
        try {
            float[] f = GeoTheKnife.getLatitudineLongitudine(indirizzo);
            if (f == null) {
                return false;
            }
            setCoordinateGuest(new double[] { f[0], f[1] });
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<String> elencoCitta() throws RemoteException {
        try {
            return ristoranteDAO.elencoCitta();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    @Override
    public List<Ristorante> cercaRistorante(String citta, String cucina, Integer fasciaPrezzo, Boolean delivery,
            Boolean prenotazione, Integer stelleMin, Integer idUtente, Integer raggioKm, int pagina)
            throws RemoteException {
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
                double[] coord = (idUtente != null)
                        ? coordinateDomicilio(idUtente)
                        : getCoordinateGuest();
                if (coord != null) {
                    lat = coord[0];
                    lon = coord[1];
                }
            }

            return ristoranteDAO.cerca(filtroCitta, cucina, fasciaPrezzo, delivery, prenotazione, stelleMin,
                    lat, lon, raggioKm, pagina);
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    private double[] coordinatePerCitta(String citta) {
        String chiave = citta.trim().toLowerCase();
        double[] coord;
        synchronized (coordinateCitta) {
            coord = coordinateCitta.get(chiave);
        }
        if (coord == null) {
            try {
                float[] f = GeoTheKnife.getLatitudineLongitudine(citta.trim());
                if (f != null) {
                    coord = new double[] { f[0], f[1] };
                    synchronized (coordinateCitta) {
                        coordinateCitta.put(chiave, coord);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return coord;
    }

    private double[] coordinateDomicilio(int idUtente) throws SQLException {
        double[] coord;
        synchronized (coordinateUtenti) {
            coord = coordinateUtenti.get(idUtente);
        }
        if (coord == null) {
            String indirizzo = utenteDAO.getIndirizzo(idUtente);
            if (indirizzo == null || indirizzo.isBlank()) {
                return null;
            }
            try {
                float[] f = GeoTheKnife.getLatitudineLongitudine(indirizzo);
                if (f != null) {
                    coord = new double[] { f[0], f[1] };
                    synchronized (coordinateUtenti) {
                        coordinateUtenti.put(idUtente, coord);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return coord;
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