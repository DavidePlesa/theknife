package theknife.common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface TheKnifeService extends Remote {

        Utente login(String username, String passwordCifrata) throws RemoteException;

        boolean registrazione(String nome, String cognome, String username, String passwordCifrata,
                        String luogoDomicilio, String ruolo) throws RemoteException;

        boolean validaDomicilio(String domicilio) throws RemoteException;

        double[] geolocalizza(String indirizzo) throws RemoteException;

        List<String> elencoCitta() throws RemoteException;

        List<String> elencoCucine() throws RemoteException;

        List<String> elencoFascePrezzo() throws RemoteException;

        List<Ristorante> cercaRistorante(String citta, String cucina, Integer fasciaPrezzo, Boolean delivery,
                        Boolean prenotazione, Integer stelleMin, Integer idUtente, double[] posizioneGuest,
                        Integer raggioKm, int pagina) throws RemoteException;
}