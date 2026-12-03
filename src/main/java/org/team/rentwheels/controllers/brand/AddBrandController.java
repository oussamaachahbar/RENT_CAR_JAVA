package org.team.rentwheels.controllers.brand;

import com.jfoenix.controls.JFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.User;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddBrandController {

    @FXML private TextField NameBrandPut;
    @FXML private TextField PaysBrandPut;
    @FXML private TextField DescriptionBrandPut;
    @FXML private JFXButton ChoisirImage;
    @FXML private ImageView ImageBrand;
    @FXML private Label Message;
    @FXML private JFXButton SaveBrand;
    @FXML private JFXButton AnnulerBrand;

    private String logoPath = "";

    @FXML
    void ChoisirImageAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            logoPath = file.toURI().toString();
            ImageBrand.setImage(new Image(logoPath));
        }
    }

    @FXML
    void SaveBrandAction(ActionEvent event) {
        String name = NameBrandPut.getText();
        String country = PaysBrandPut.getText();
        String description = DescriptionBrandPut.getText();

        if (name.isEmpty() || country.isEmpty()) {
            Message.setText("Le nom et le pays sont obligatoires.");
            return;
        }

        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null || currentUser.getAgency() == null) {
            Message.setText("Erreur : Vous devez être connecté en tant qu'Admin d'une agence.");
            return;
        }

        String sql = "INSERT INTO brands (agency_id, name, country, logo, description) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getAgency().getAgencyId());
            ps.setString(2, name);
            ps.setString(3, country);
            ps.setString(4, logoPath);
            ps.setString(5, description);
            ps.executeUpdate();
            ((Stage) Message.getScene().getWindow()).close();
        } catch (SQLException e) {
            e.printStackTrace();
            Message.setText("Erreur BDD : " + e.getMessage());
        }
    }

    @FXML
    void AnnulerBrandAction(ActionEvent event) {
        ((Stage) AnnulerBrand.getScene().getWindow()).close();
    }
}