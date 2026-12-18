package theknife.client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import theknife.common.Utente;

public class ProfileController {

    @FXML
    private Label titoloUtente;
    @FXML
    private Label titoloNomeUtente;
    @FXML
    private Label sottotitoloUtente;

    @FXML
    private Button btnIndietro;

    @FXML
    private VBox card1;
    @FXML
    private VBox card2;
    @FXML
    private VBox card3;
    @FXML
    private VBox card4;

    private Utente utente;
    private double[] posizioneGuest;

    @FXML
    public void initialize() {
        card4.managedProperty().bind(card4.visibleProperty());
    }

    public void init(Utente utente, double[] posizioneGuest) {
        this.utente = utente;
        this.posizioneGuest = posizioneGuest;

        if (utente != null) {
            titoloNomeUtente.setText(utente.getNome());
            // Controllo ruolo
            boolean isRistoratore = utente.getRuolo() != null
                    && utente.getRuolo().equalsIgnoreCase("RISTORATORE");
            card4.setVisible(isRistoratore);
        } else {
            card4.setVisible(false);
        }
    }

    @FXML
    private void handleApriDatiProfilo() {
        // TODO: usa GestoreRichieste.getInstance().exec(...) per caricare i dati del profilo
    }

    @FXML
    private void handleApriPreferiti() {
        // TODO: usa GestoreRichieste.getInstance().exec(...) per caricare i preferiti
    }

    @FXML
    private void handleApriRecensioni() {
        // TODO: usa GestoreRichieste.getInstance().exec(...) per caricare le recensioni
    }

    @FXML
    private void handleApriAreaSpeciale() {
        // TODO: usa GestoreRichieste.getInstance().exec(...) per caricare i ristoranti del ristoratore
    }

    @FXML
    private void handleTornaAllaHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("HomeView.fxml"));
            Parent root = loader.load();

            HomeController homeController = loader.getController();
            homeController.init(utente, posizioneGuest);

            SceneManager.cambiaView(btnIndietro, root, "TheKnife - Home");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}