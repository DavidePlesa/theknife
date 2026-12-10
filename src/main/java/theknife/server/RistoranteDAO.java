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

    static final String CUCINE_AGG = """
            (SELECT string_agg(t.nome, ', ' ORDER BY t.nome)
               FROM ristorante_cucina rc
               JOIN tipicucina t ON t.id = rc.id_cucina
              WHERE rc.id_ristorante = r.id) AS tipo_cucina
            """;

    private static final String DISTANZA_KM = "sqrt(power((l.latitudine - ?) * 111.0, 2) "
            + "+ power((l.longitudine - ?) * 111.0 * cos(radians(?)), 2))";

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

    public List<Ristorante> cerca(String citta, String cucina, Integer fasciaPrezzo,
            Boolean delivery, Boolean prenotazione, Integer stelleMin,
            Double lat, Double lon, Integer raggioKm, int pagina) throws SQLException {

        List<Ristorante> lista = new ArrayList<>();
        int pageSize = 10;
        int offset = (pagina - 1) * pageSize;

        boolean hasCitta = citta != null && !citta.isBlank();
        boolean hasCucina = cucina != null && !cucina.isBlank();
        boolean perDistanza = !hasCitta && lat != null && lon != null && raggioKm != null;

        StringBuilder query = new StringBuilder(
                "SELECT r.*, l.location, l.address, l.latitudine, l.longitudine, "
                        + CUCINE_AGG
                        + "FROM ristorantitheknife r "
                        + "JOIN luoghi l ON l.id = r.id_luogo "
                        + "WHERE 1=1 ");

        // L'ordine in cui si accodano i filtri è lo stesso dei set... più sotto.
        if (perDistanza)
            query.append("AND ").append(DISTANZA_KM).append(" <= ? ");
        if (hasCitta)
            query.append("AND starts_with(LOWER(l.location), LOWER(?)) ");
        if (hasCucina)
            query.append("""
                    AND EXISTS (SELECT 1
                                  FROM ristorante_cucina rc
                                  JOIN tipicucina t ON t.id = rc.id_cucina
                                 WHERE rc.id_ristorante = r.id
                                   AND LOWER(t.nome) = LOWER(?))\s
                    """);
        if (fasciaPrezzo != null)
            query.append("AND char_length(r.price) = ? ");
        if (delivery != null)
            query.append("AND r.delivery = ? ");
        if (prenotazione != null)
            query.append("AND r.booking = ? ");
        if (stelleMin != null)
            query.append("AND (SELECT AVG(voto) FROM recensioni WHERE id_ristorante = r.id) >= ? ");

        if (perDistanza)
            query.append("ORDER BY ").append(DISTANZA_KM).append(", r.id ");
        else
            query.append("ORDER BY r.id ");
        query.append("LIMIT ? OFFSET ?");

        try (Connection conn = dbManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query.toString())) {
            int i = 1;
            if (perDistanza) {
                pstmt.setDouble(i++, lat);
                pstmt.setDouble(i++, lon);
                pstmt.setDouble(i++, lat);
                pstmt.setInt(i++, raggioKm);
            }
            if (hasCitta)
                pstmt.setString(i++, citta.trim());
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
                pstmt.setDouble(i++, lat);
            }
            pstmt.setInt(i++, pageSize);
            pstmt.setInt(i, offset);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next())
                    lista.add(mapRistoranteCompatto(rs));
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

}
