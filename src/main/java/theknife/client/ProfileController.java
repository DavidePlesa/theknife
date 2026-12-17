package theknife.client;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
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
        // Lega managed a visible una sola volta
        card4.managedProperty().bind(card4.visibleProperty());

        // Click su card1: Il mio profilo
        card1.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                apriDatiProfilo();
            }
        });

        // Click su card2: I miei preferiti
        card2.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                apriPreferiti();
            }
        });

        // Click su card3: Le mie recensioni
        card3.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                apriRecensioni();
            }
        });

        // Click su card4: Area speciale
        card4.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                apriAreaSpeciale();
            }
        });

        // Click su Torna indietro
        btnIndietro.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                tornaAllaHome();
            }
        });
    }

    public void init(Utente utente, double[] posizioneGuest) {
        this.utente = utente;
        this.posizioneGuest = posizioneGuest;

        if (utente != null) {
            titoloNomeUtente.setText(utente.getNome());

            // Sostituisci questa condizione con il tuo controllo reale (es. utente.isRistoratore() / getRuolo())
            boolean mostraQuartaCard = false;
            card4.setVisible(mostraQuartaCard);
        }
    }

    private void apriDatiProfilo() {
        System.out.println("Apri: Il mio profilo");
        // TODO: carica la view dei dati profilo
    }

    private void apriPreferiti() {
        System.out.println("Apri: I miei preferiti");
        // TODO: carica la view dei preferiti
    }

    private void apriRecensioni() {
        System.out.println("Apri: Le mie recensioni");
        // TODO: carica la view delle recensioni
    }

    private void apriAreaSpeciale() {
        System.out.println("Apri: Area speciale");
        // TODO: carica la view riservata (es. gestione ristoranti)
    }

    private void tornaAllaHome() {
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

