package org.team.rentwheels.controllers.custumer;

import com.jfoenix.controls.JFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddCustomerController {

    @FXML private TextField NomCustomer;
    @FXML private TextField EmailCustomer;
    @FXML private TextField PhoneCustomer;
    @FXML private Label Message;
    @FXML private JFXButton SaveCustomer;
    @FXML private JFXButton AnnulerCustomer;

    @FXML
    void AnnulerCustomerAction(ActionEvent event) {
        ((Stage) AnnulerCustomer.getScene().getWindow()).close();
    }

    @FXML
    void SaveCustomerAction(ActionEvent event) {
        String fullName = NomCustomer.getText();
        String email = EmailCustomer.getText();
        String phone = PhoneCustomer.getText();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Message.setText("Tous les champs sont obligatoires.");
            return;
        }

        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null || currentUser.getAgency() == null) {
            Message.setText("Erreur : Vous devez être connecté en tant qu'Admin.");
            return;
        }

        String defaultPassword = "RentWheels2026!";
        String hashedPassword = BCrypt.hashpw(defaultPassword, BCrypt.gensalt());

        String sql = "INSERT INTO users (full_name, email, phone, password_hash, role, agency_id, damage_count, blocked) VALUES (?, ?, ?, ?, ?, ?, 0, false)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, hashedPassword);
            ps.setString(5, Role.CUSTOMER.name());
            ps.setInt(6, currentUser.getAgency().getAgencyId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Client ajouté avec succès.\nMot de passe par défaut : " + defaultPassword);
                alert.showAndWait();
                ((Stage) Message.getScene().getWindow()).close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                Message.setText("Cet email est déjà utilisé.");
            } else {
                Message.setText("Erreur BDD : " + e.getMessage());
            }
        }
    }
}