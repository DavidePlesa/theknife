package theknife.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface TheKnifeService extends Remote {

    Utente login(String username, String passwordCifrata) throws RemoteException;
    
    boolean registrazione(String nome, String cognome, String username, String passwordCifrata, String luogoDomicilio,
            String ruolo) throws RemoteException;

    boolean validaDomicilio(String domicilio) throws RemoteException;
}