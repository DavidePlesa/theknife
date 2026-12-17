package theknife.client;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import theknife.common.Ristorante;
import theknife.common.Utente;

public class RestaurantDetailController {

    @FXML
    private Label nomeLabel;
    @FXML
    private Label votoBadgeLabel;
    @FXML
    private Label headerCucinaLabel;
    @FXML
    private Label headerCittaLabel;

    @FXML
    private Label mediaVotiLabel;
    @FXML
    private Label telefonoLabel;
    @FXML
    private Label cittaLabel;
    @FXML
    private Label indirizzoLabel;
    @FXML
    private Label sitoWebLabel;

    @FXML
    private Label cucinaLabel;
    @FXML
    private Label bookingLabel;
    @FXML
    private Label deliveryLabel;
    @FXML
    private Label stelleLabel;
    @FXML
    private Label serviziLabel;

    @FXML
    private Label descrizioneLabel;

    @FXML
    private Button btnVediRecensioni;
    @FXML
    private Button btnScriviRecensione;
    @FXML
    private Button btnPreferiti;

    private Ristorante ristorante;
    private Utente utente;
    private Parent homeRoot;

    public void init(Ristorante ristorante, Utente utente, Parent homeRoot) {
        this.ristorante = ristorante;
        this.utente = utente;
        this.homeRoot = homeRoot;

        nomeLabel.setText(normalizzaTesto(ristorante.getNome()));
        headerCucinaLabel.setText(normalizzaTesto(ristorante.getTipoCucina()));
        headerCittaLabel.setText(normalizzaTesto(ristorante.getLocation()));

        votoBadgeLabel.setText("★ N/D");
        mediaVotiLabel.setText("Non disponibile");

        telefonoLabel.setText(normalizzaTesto(ristorante.getPhoneNumber()));
        cittaLabel.setText(normalizzaTesto(ristorante.getLocation()));
        indirizzoLabel.setText(normalizzaTesto(ristorante.getAddress()));
        sitoWebLabel.setText(normalizzaTesto(ristorante.getWebsiteUrl()));

        cucinaLabel.setText(normalizzaTesto(ristorante.getTipoCucina()));
        bookingLabel.setText(ristorante.isBooking() ? "Sì" : "No");
        deliveryLabel.setText(ristorante.isDelivery() ? "Sì" : "No");
        stelleLabel.setText(formattaStelle(ristorante.getAward(), ristorante.isGreenStar()));
        serviziLabel.setText(normalizzaTesto(ristorante.getFacilitiesAndServices()));

        descrizioneLabel.setText(normalizzaTesto(ristorante.getDescription()));

        boolean guest = (utente == null);
        btnScriviRecensione.setVisible(!guest);
        btnPreferiti.setVisible(!guest);
    }

    private String normalizzaTesto(String val) {
        if (val == null || val.isBlank()) {
            return "Non disponibile";
        }
        return val.trim();
    }

    private String formattaStelle(String award, boolean greenStar) {
        boolean haAward = (award != null && !award.isBlank());
        if (!haAward && !greenStar) {
            return "Nessuna";
        }
        if (haAward && greenStar) {
            return award.trim() + " • Stella Verde";
        }
        return haAward ? award.trim() : "Stella Verde";
    }

    @FXML
    private void handleTornaAllaLista() {
        if (homeRoot == null || nomeLabel.getScene() == null) {
            return;
        }
        SceneManager.cambiaView(nomeLabel, homeRoot, "TheKnife - Home");
    }

    @FXML
    private void handleVediRecensioni() {
        // da collegare alla vista recensioni
    }

    @FXML
    private void handleScriviRecensione() {
        // da collegare al form recensione
    }

    @FXML
    private void handlePreferiti() {
        // da collegare al servizio preferiti
    }
}