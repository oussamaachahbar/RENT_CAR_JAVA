package org.team.rentwheels.controllers.paiement;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.team.rentwheels.models.Reservation;
import org.team.rentwheels.services.ReservationService;

import java.math.BigDecimal;
import java.sql.SQLException;

public class PaiementController {

    @FXML private TextField cardNumberField;
    @FXML private TextField expiryDateField;
    @FXML private TextField cvvField;
    @FXML private TextField cardHolderField;
    @FXML private Label amountLabel;

    private Reservation reservation;
    private final ReservationService reservationService = new ReservationService();

    public void setReservation(Reservation r) {
        this.reservation = r;
        if (r != null && r.getTotalPrice() != null) {
            amountLabel.setText("Montant : " + r.getTotalPrice() + " DH");
        }
    }

    @FXML
    void processPayment() {
        if (cardNumberField.getText().isEmpty() || expiryDateField.getText().isEmpty() ||
                cvvField.getText().isEmpty() || cardHolderField.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Erreur", "Veuillez remplir toutes les informations de la carte.");
            return;
        }

        payBtn.setDisable(true);
        payBtn.setText("Traitement en cours...");


        try {
            reservationService.markReservationAsPaid(reservation.getReservationId());

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Paiement effectué avec succès !\nMerci de votre confiance.");

            Stage stage = (Stage) payBtn.getScene().getWindow();
            stage.close();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'enregistrement du paiement : " + e.getMessage());
            payBtn.setDisable(false);
            payBtn.setText("Payer");
        }
    }

    @FXML private javafx.scene.control.Button payBtn;

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}