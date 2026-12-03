package org.team.rentwheels.controllers.brand;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.team.rentwheels.models.Brand;

public class ImageBrandController {

    @FXML private Label BrandBrand;
    @FXML private Label CountryCountry;
    @FXML private ImageView ImaageBrrand;
    @FXML private Label DescriptionLabel;

    public void setImage(Brand brand) {
        BrandBrand.setText(brand.getName());
        CountryCountry.setText(brand.getCountry() != null ? brand.getCountry() : "N/A");
        DescriptionLabel.setText(brand.getDescription() != null ? brand.getDescription() : "Aucune description");
        if (brand.getLogo() != null && !brand.getLogo().isEmpty()) {
            try {
                Image image = new Image(brand.getLogo());
                ImaageBrrand.setImage(image);
            } catch (Exception e) {
                System.out.println("Impossible de charger l'image : " + e.getMessage());
            }
        }
    }
}