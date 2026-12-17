package theknife.client;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import theknife.common.Ristorante;
import theknife.common.Utente;

import java.util.ArrayList;
import java.util.List;

public class HomeController {

    private static final int PAGE_SIZE = 10;
    private static final int COLONNE_GRIGLIA = 3;

    @FXML
    private Label benvenutoLabel;
    @FXML
    private Label inizialeLabel;

    @FXML
    private ComboBox<String> comboCucina;
    @FXML
    private ComboBox<String> comboCitta;
    @FXML
    private ComboBox<String> comboPrezzo;
    @FXML
    private Spinner<Integer> spinnerValutazione;
    @FXML
    private CheckBox checkDelivery;
    @FXML
    private CheckBox checkPrenotazione;
    @FXML
    private Slider sliderRaggio;
    @FXML
    private Label raggioValore;
    @FXML
    private Button btnLogout;

    @FXML
    private Label titoloRistoranti;
    @FXML
    private Label labelRisultati;
    @FXML
    private GridPane gridPane;
    @FXML
    private Button btnPrev;
    @FXML
    private Button btnNext;
    @FXML
    private Label labelPagina;

    private Utente utente;
    private int paginaCorrente = 1;
    private int numeroRichiesta = 0;

    private final List<String> tutteLeCitta = new ArrayList<>();
    private boolean aggiornandoCitta = false;

    private final List<String> tutteLeCucine = new ArrayList<>();
    private boolean aggiornandoCucina = false;

    private double[] posizioneGuest;

    public void init(Utente utente, double[] posizioneGuest) {
        this.utente = utente;
        this.posizioneGuest = posizioneGuest;

        if (utente != null) {
            benvenutoLabel.setText(utente.getNome() + "!");
            inizialeLabel.setText(String.valueOf(utente.getNome().charAt(0)).toUpperCase());
        } else {
            benvenutoLabel.setText("Guest!");
            inizialeLabel.setText("?");
        }
        caricaCitta();
        caricaCucine();
        caricaRistoranti();
    }

    @FXML
    public void initialize() {
        sliderRaggio.valueProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldVal, Number newVal) {
                raggioValore.setText(newVal.intValue() + " km");
            }
        });

        if (spinnerValutazione.getValueFactory() == null) {
            spinnerValutazione.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 0));
        }

        comboCitta.getEditor().textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                if (aggiornandoCitta)
                    return;
                if (nuovo != null && nuovo.equals(comboCitta.getValue()))
                    return;

                String filtro = (nuovo == null) ? "" : nuovo.trim().toLowerCase();
                List<String> filtrate = new ArrayList<>();

                for (String c : tutteLeCitta) {
                    if (filtro.isEmpty() || c.toLowerCase().startsWith(filtro)) {
                        filtrate.add(c);
                    }
                }

                aggiornandoCitta = true;
                comboCitta.getItems().setAll(filtrate);
                if (nuovo != null && !nuovo.equals(comboCitta.getEditor().getText())) {
                    comboCitta.getEditor().setText(nuovo);
                    comboCitta.getEditor().positionCaret(nuovo.length());
                }
                aggiornandoCitta = false;

                if (!filtro.isEmpty() && comboCitta.getEditor().isFocused() && !filtrate.isEmpty()) {
                    comboCitta.show();
                } else {
                    comboCitta.hide();
                }
            }
        });

        comboCucina.getEditor().textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                if (aggiornandoCucina)
                    return;
                if (nuovo != null && nuovo.equals(comboCucina.getValue()))
                    return;

                String filtro = (nuovo == null) ? "" : nuovo.trim().toLowerCase();
                List<String> filtrate = new ArrayList<>();

                for (String c : tutteLeCucine) {
                    if (filtro.isEmpty() || c.toLowerCase().startsWith(filtro)) {
                        filtrate.add(c);
                    }
                }

                aggiornandoCucina = true;
                comboCucina.getItems().setAll(filtrate);
                if (nuovo != null && !nuovo.equals(comboCucina.getEditor().getText())) {
                    comboCucina.getEditor().setText(nuovo);
                    comboCucina.getEditor().positionCaret(nuovo.length());
                }
                aggiornandoCucina = false;

                if (!filtro.isEmpty() && !filtro.equals("tutte") && comboCucina.getEditor().isFocused() && !filtrate.isEmpty()) {
                    comboCucina.show();
                } else {
                    comboCucina.hide();
                }
            }
        });

        comboPrezzo.getItems().setAll("Tutti", "€", "€€", "€€€", "€€€€");
        comboPrezzo.setValue("Tutti");
    }

    @FXML
    private void handleCerca() {
        paginaCorrente = 1;
        caricaRistoranti();
    }

    @FXML
    private void handlePrev() {
        if (paginaCorrente > 1) {
            paginaCorrente--;
            caricaRistoranti();
        }
    }

    @FXML
    private void handleNext() {
        paginaCorrente++;
        caricaRistoranti();
    }

    private void caricaCitta() {
        GestoreRichieste.getInstance().exec(
                new Operazione<List<String>>() {
                    @Override
                    public List<String> esegui() throws Exception {
                        return GestoreRichieste.getInstance().getService().elencoCitta();
                    }
                },
                new Esito<List<String>>() {
                    @Override
                    public void successo(List<String> citta) {
                        tutteLeCitta.clear();
                        if (citta != null) {
                            tutteLeCitta.addAll(citta);
                        }
                        comboCitta.getItems().setAll(tutteLeCitta);
                    }

                    @Override
                    public void errore(Exception e) {
                        e.printStackTrace();
                    }
                });
    }

    private void caricaCucine() {
        GestoreRichieste.getInstance().exec(
                new Operazione<List<String>>() {
                    @Override
                    public List<String> esegui() throws Exception {
                        return GestoreRichieste.getInstance().getService().elencoCucine();
                    }
                },
                new Esito<List<String>>() {
                    @Override
                    public void successo(List<String> cucine) {
                        tutteLeCucine.clear();
                        if (cucine != null) {
                            tutteLeCucine.addAll(cucine);
                        }
                        comboCucina.getItems().setAll(tutteLeCucine);
                    }

                    @Override
                    public void errore(Exception e) {
                        e.printStackTrace();
                    }
                });
    }

    private void caricaRistoranti() {
        final String citta = normalizzaCombo(comboCitta);
        final String cucina = normalizzaCombo(comboCucina);
        final Boolean delivery = checkDelivery.isSelected() ? Boolean.TRUE : null;
        final Boolean prenotazione = checkPrenotazione.isSelected() ? Boolean.TRUE : null;

        String prezzo = comboPrezzo.getValue();
        final Integer fasciaPrezzo = (prezzo == null || prezzo.equals("Tutti")) ? null
                : Integer.valueOf(prezzo.length());

        Integer valStelle = spinnerValutazione.getValue();
        final Integer stelleMin = (valStelle != null && valStelle > 0) ? valStelle : null;

        final Integer idUtente = (citta == null && utente != null) ? Integer.valueOf(utente.getId()) : null;

        final Integer raggioKm = Integer.valueOf((int) sliderRaggio.getValue());

        final double[] guest = posizioneGuest;

        titoloRistoranti.setText(citta != null
                ? "Ristoranti entro " + raggioKm + " km da " + citta
                : "Ristoranti Vicini");

        final int pagina = paginaCorrente;
        final int idRichiesta = ++numeroRichiesta;

        labelRisultati.setText("Ricerca in corso...");
        btnPrev.setDisable(true);
        btnNext.setDisable(true);

        GestoreRichieste.getInstance().exec(
                new Operazione<List<Ristorante>>() {
                    @Override
                    public List<Ristorante> esegui() throws Exception {
                        return GestoreRichieste.getInstance().getService().cercaRistorante(
                                citta, cucina, fasciaPrezzo, delivery, prenotazione, stelleMin,
                                idUtente, guest, raggioKm, pagina);
                    }
                },
                new Esito<List<Ristorante>>() {
                    @Override
                    public void successo(List<Ristorante> risultato) {
                        if (idRichiesta != numeroRichiesta)
                            return;
                        aggiornaGriglia(risultato);
                    }

                    @Override
                    public void errore(Exception e) {
                        if (idRichiesta != numeroRichiesta)
                            return;
                        e.printStackTrace();
                        labelRisultati.setText("Errore di connessione al server.");
                        btnPrev.setDisable(paginaCorrente <= 1);
                    }
                });
    }

    private void aggiornaGriglia(List<Ristorante> ristoranti) {
        gridPane.getChildren().clear();
        labelPagina.setText("Pagina " + paginaCorrente);
        btnPrev.setDisable(paginaCorrente <= 1);

        if (ristoranti == null || ristoranti.isEmpty()) {
            labelRisultati.setText("Nessun ristorante trovato.");
            btnNext.setDisable(true);
            return;
        }

        int col = 0;
        int row = 0;

        for (Ristorante r : ristoranti) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("RestaurantCardView.fxml"));
                Parent card = loader.load();

                RestaurantCardController cardController = loader.getController();
                cardController.setRistorante(r);
                cardController.setHomeController(this);

                gridPane.add(card, col, row);

                col++;
                if (col == COLONNE_GRIGLIA) {
                    col = 0;
                    row++;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        labelRisultati.setText("Mostrati " + ristoranti.size() + " ristoranti");
        btnNext.setDisable(ristoranti.size() < PAGE_SIZE);
    }

    public void apriDettaglio(Ristorante ristorante) {
        /* 
            if (ristorante == null || gridPane.getScene() == null) {
                return;
            }
        */
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("RestourantDetailView.fxml"));
            Parent root = loader.load();
            RestaurantDetailController controller = loader.getController();
            controller.init(ristorante, utente, gridPane.getScene().getRoot());
            String titolo = "TheKnife - " + (ristorante.getNome() != null ? ristorante.getNome() : "Dettaglio");
            SceneManager.cambiaView(gridPane, root, titolo);
        } catch (Exception e) {
            labelRisultati.setText("Errore nel caricamento del ristorante.");
            e.printStackTrace();
        }
    }

    private String normalizzaCombo(ComboBox<String> combo) {
        String val = combo.isEditable() ? combo.getEditor().getText() : combo.getValue();
        if (val == null || val.isBlank() || val.equalsIgnoreCase("Tutte")) {
            return null;
        }
        return val.trim();
    }

    @FXML
    private void handleLogout() {
        numeroRichiesta++;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainView.fxml"));
            Parent root = loader.load();
            SceneManager.cambiaView(benvenutoLabel, root, "TheKnife - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

     @FXML
    private void handleApriProfilo() {
        if (utente == null) {
            return;
        }

        numeroRichiesta++;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ProfileView.fxml"));
            Parent root = loader.load();

            ProfileController profileController = loader.getController();
            profileController.init(utente, posizioneGuest);

            SceneManager.cambiaView(benvenutoLabel, root, "TheKnife - Profilo");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
	
}