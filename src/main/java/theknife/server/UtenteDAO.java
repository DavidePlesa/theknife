package theknife.server;

import theknife.common.Utente;
import java.sql.*;

public class UtenteDAO {

    private DBManager dbManager;

    public UtenteDAO(DBManager dbManager) {
        this.dbManager = dbManager;
    }

    public Utente autentica(String username, String passwordCifrata) {
        String query = "SELECT * FROM utenti WHERE username = ? AND password_hash = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, passwordCifrata);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Utente(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getString("username"),
                        rs.getString("ruolo"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean registra(String nome, String cognome, String username,
            String passwordCifrata, String luogoDomicilio, String ruolo) throws SQLException {
        String query = """
                INSERT INTO utenti (nome, cognome, username, password_hash, indirizzo_geolocalizzato, ruolo)
                VALUES (?, ?, ?, ?, ?, ?::tipo_utente)
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, nome);
            pstmt.setString(2, cognome);
            pstmt.setString(3, username);
            pstmt.setString(4, passwordCifrata);
            pstmt.setString(5, luogoDomicilio);
            pstmt.setString(6, ruolo);
            return pstmt.executeUpdate() > 0;
        }
    }

    public String getIndirizzo(int idUtente) throws SQLException {
        String query = "SELECT indirizzo_geolocalizzato FROM utenti WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, idUtente);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next())
                    return rs.getString(1);
            }
        }
        return null;
    }
}