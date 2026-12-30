package theknife.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import theknife.common.Ristorante;

public class RistoranteDAO {

    private DBManager dbManager;

    static final String CUCINE_AGG = "(SELECT string_agg(t.nome, ', ' ORDER BY t.nome) "
            + "FROM ristorante_cucina rc "
            + "JOIN tipicucina t ON t.id = rc.id_cucina "
            + "WHERE rc.id_ristorante = r.id) AS tipo_cucina ";

    private static final String DISTANZA_UTENTE = "sqrt(power((l.latitudine - ?) * 111.0, 2) "
            + "+ power((l.longitudine - ?) * 111.0, 2))";

    private static final String DISTANZA_DA_CITTA = "sqrt(power((l.latitudine - pc.lat) * 111.0, 2) "
            + "+ power((l.longitudine - pc.lon) * 111.0, 2))";

    public RistoranteDAO(DBManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<String> elencoCitta() throws SQLException {
        List<String> citta = new ArrayList<>();
        String query = "SELECT DISTINCT location FROM luoghi WHERE location IS NOT NULL ORDER BY location";
        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next())
                citta.add(rs.getString(1));
        }
        return citta;
    }

    public List<String> elencoCucine() throws SQLException {
        List<String> cucine = new ArrayList<>();
        String query = "SELECT DISTINCT TRIM(nome) AS nome FROM tipicucina WHERE nome IS NOT NULL AND TRIM(nome) <> '' ORDER BY nome";
        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next())
                cucine.add(rs.getString(1));
        }
        return cucine;
    }

    public List<String> elencoFascePrezzo() throws SQLException {
        List<String> fascePrezzo = new ArrayList<>();
        String query = "SELECT TRIM(prezzo) AS fascia FROM ristoranti "
                + "WHERE prezzo IS NOT NULL "
                + "GROUP BY TRIM(prezzo) "
                + "ORDER BY LENGTH(TRIM(prezzo))";

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                fascePrezzo.add(rs.getString(1));
            }
        }
        return fascePrezzo;
    }

    public List<Ristorante> cerca(String citta, String cucina, Integer fasciaPrezzo,
            Boolean delivery, Boolean prenotazione, Integer stelleMin,
            Double lat, Double lon, Integer raggioKm, int pagina) throws SQLException {

        List<Ristorante> lista = new ArrayList<>();
        int pageSize = 10;
        int daSaltare = (pagina - 1) * pageSize;

        boolean hasCitta = citta != null && !citta.isBlank();
        boolean hasCucina = cucina != null && !cucina.isBlank();
        boolean raggioCitta = hasCitta && raggioKm != null;
        boolean perDistanza = !hasCitta && lat != null && lon != null && raggioKm != null;

        StringBuilder query = new StringBuilder();
        query.append("SELECT r.*, l.location, l.address, l.latitudine, l.longitudine, ")
                .append(CUCINE_AGG)
                .append("FROM ristorantitheknife r ")
                .append("JOIN luoghi l ON l.id = r.id_luogo ");
        // posizione media della città, serve solo per la ricerca nel raggio
        if (raggioCitta)
            query.append(", (SELECT AVG(latitudine) AS lat, AVG(longitudine) AS lon "
                    + "FROM luoghi WHERE location ILIKE ?) AS pc ");
        query.append("WHERE 1=1 ");
        if (perDistanza)
            query.append("AND ").append(DISTANZA_UTENTE).append(" <= ? ");
        if (hasCitta) {
            query.append("AND (l.location ILIKE ? ");
            if (raggioCitta)
                query.append("OR ").append(DISTANZA_DA_CITTA).append(" <= ? ");
            query.append(") ");
        }
        if (hasCucina)
            query.append("AND EXISTS (SELECT 1 "
                    + "FROM ristorante_cucina rc "
                    + "JOIN tipicucina t ON t.id = rc.id_cucina "
                    + "WHERE rc.id_ristorante = r.id "
                    + "AND t.nome ILIKE ?) ");
        if (fasciaPrezzo != null)
            query.append("AND char_length(r.price) = ? ");
        if (delivery != null)
            query.append("AND r.delivery = ? ");
        if (prenotazione != null)
            query.append("AND r.booking = ? ");
        if (stelleMin != null)
            query.append("AND (SELECT AVG(voto) FROM recensioni WHERE id_ristorante = r.id) >= ? ");

        if (perDistanza)
            query.append("ORDER BY ").append(DISTANZA_UTENTE).append(", r.id");
        else if (raggioCitta)
            query.append("ORDER BY ").append(DISTANZA_DA_CITTA).append(", r.id");
        else
            query.append("ORDER BY r.id");

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query.toString())) {
            int i = 1;
            if (raggioCitta)
                pstmt.setString(i++, citta.trim() + "%");
            if (perDistanza) {
                pstmt.setDouble(i++, lat);
                pstmt.setDouble(i++, lon);
                pstmt.setInt(i++, raggioKm);
            }
            if (hasCitta) {
                pstmt.setString(i++, citta.trim() + "%");
                if (raggioCitta)
                    pstmt.setInt(i++, raggioKm);
            }
            if (hasCucina)
                pstmt.setString(i++, cucina.trim());
            if (fasciaPrezzo != null)
                pstmt.setInt(i++, fasciaPrezzo);
            if (delivery != null)
                pstmt.setBoolean(i++, delivery);
            if (prenotazione != null)
                pstmt.setBoolean(i++, prenotazione);
            if (stelleMin != null)
                pstmt.setInt(i++, stelleMin);
            if (perDistanza) {
                pstmt.setDouble(i++, lat);
                pstmt.setDouble(i++, lon);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                // conto tutte le righe, ma tengo solo quelle della pagina richiesta
                int totale = 0;
                while (rs.next()) {
                    if (totale >= daSaltare && lista.size() < pageSize)
                        lista.add(mapRistoranteCompleto(rs));
                    totale++;
                }
                for (Ristorante r : lista)
                    r.setTotaleRisultati(totale);
            }
        }
        return lista;
    }

    private Ristorante mapRistoranteCompatto(ResultSet rs) throws SQLException {
        return new Ristorante(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getInt("id_proprietario"),
                rs.getString("location"),
                rs.getString("address"),
                rs.getDouble("latitudine"),
                rs.getDouble("longitudine"),
                rs.getString("price"),
                rs.getBoolean("delivery"),
                rs.getBoolean("booking"),
                rs.getString("tipo_cucina"));
    }

    private Ristorante mapRistoranteCompleto(ResultSet rs) throws SQLException {
        return new Ristorante(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getInt("id_proprietario"),
                rs.getString("location"),
                rs.getString("address"),
                rs.getDouble("latitudine"),
                rs.getDouble("longitudine"),
                rs.getString("price"),
                rs.getString("phone_number"),
                rs.getString("url"),
                rs.getString("website_url"),
                rs.getString("award"),
                rs.getBoolean("green_star"),
                rs.getString("facilities_and_services"),
                rs.getString("description"),
                rs.getBoolean("delivery"),
                rs.getBoolean("booking"),
                rs.getString("tipo_cucina"));
    }

}