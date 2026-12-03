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
import org.team.rentwheels.models.Brand;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpdateBrandController {

    @FXML private TextField NameBrandUpdate;
    @FXML private TextField PaysBrandUpdate;
    @FXML private TextField DescriptionBrandUpdate;
    @FXML private ImageView ImageBrand;
    @FXML private Label Message;
    @FXML private JFXButton AnnulerBrandUpdate;

    private Brand brandToUpdate;
    private String newLogoPath = null;

    @FXML
    void ChoisirImageUpdateAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            newLogoPath = file.toURI().toString();
            ImageBrand.setImage(new Image(newLogoPath));
        }
    }

    @FXML
    void SaveBrandUpdateAction(ActionEvent event) {
        String name = NameBrandUpdate.getText();
        String country = PaysBrandUpdate.getText();
        String description = DescriptionBrandUpdate.getText();

        if (name.isEmpty() || country.isEmpty()) {
            Message.setText("Le nom et le pays sont obligatoires.");
            return;
        }

        String sql;
        if (newLogoPath != null) {
            sql = "UPDATE brands SET name=?, country=?, logo=?, description=? WHERE brand_id=?";
        } else {
            sql = "UPDATE brands SET name=?, country=?, description=? WHERE brand_id=?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, country);
            if (newLogoPath != null) {
                ps.setString(3, newLogoPath);
                ps.setString(4, description);
                ps.setInt(5, brandToUpdate.getBrandId());
            } else {
                ps.setString(3, description);
                ps.setInt(4, brandToUpdate.getBrandId());
            }
            ps.executeUpdate();
            ((Stage) Message.getScene().getWindow()).close();
        } catch (SQLException e) {
            e.printStackTrace();
            Message.setText("Erreur BDD : " + e.getMessage());
        }
    }

    @FXML
    void AnnulerBrandUpdateAction(ActionEvent event) {
        ((Stage) AnnulerBrandUpdate.getScene().getWindow()).close();
    }

    public void setBrand(Brand brand) {
        this.brandToUpdate = brand;
        NameBrandUpdate.setText(brand.getName());
        PaysBrandUpdate.setText(brand.getCountry());
        DescriptionBrandUpdate.setText(brand.getDescription());
        if (brand.getLogo() != null && !brand.getLogo().isEmpty()) {
            try {
                ImageBrand.setImage(new Image(brand.getLogo()));
            } catch (Exception e) {
                System.out.println("Image introuvable.");
            }
        }
    }
}