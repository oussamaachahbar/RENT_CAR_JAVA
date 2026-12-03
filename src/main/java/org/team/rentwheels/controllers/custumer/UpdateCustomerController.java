package org.team.rentwheels.controllers.custumer;

import com.jfoenix.controls.JFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpdateCustomerController {

    @FXML private TextField NomCustomerUpd;
    @FXML private TextField EmailCustomerUpd;
    @FXML private TextField PhoneCustomerUpd;
    @FXML private Label Message;
    @FXML private JFXButton SaveCustumerUpdate;
    @FXML private JFXButton AnnulerCustomerUpdt;

    private User customerToUpdate;

    public void setCustomer(User customer) {
        this.customerToUpdate = customer;
        NomCustomerUpd.setText(customer.getFullName());
        EmailCustomerUpd.setText(customer.getEmail());
        PhoneCustomerUpd.setText(customer.getPhone());
    }

    @FXML
    void AnnulerCustomerUpdtAction(ActionEvent event) {
        ((Stage) AnnulerCustomerUpdt.getScene().getWindow()).close();
    }

    @FXML
    void SaveCustumerUpdateAction(ActionEvent event) {
        String fullName = NomCustomerUpd.getText();
        String email = EmailCustomerUpd.getText();
        String phone = PhoneCustomerUpd.getText();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Message.setText("Tous les champs sont obligatoires.");
            return;
        }

        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setInt(4, customerToUpdate.getUserId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ((Stage) Message.getScene().getWindow()).close();
            } else {
                Message.setText("Échec de la modification.");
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