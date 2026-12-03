package org.team.rentwheels.controllers.car;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.team.rentwheels.models.Vehicle;

public class ImageCarController {

    @FXML private Label Brandname;
    @FXML private ImageView ImageCarr;
    @FXML private Label InsuranceEnd;
    @FXML private Label InsuranceStart;
    @FXML private Label Lastmaintenance;
    @FXML private Label MaintenanceStatus;
    @FXML private Label Model;
    @FXML private Label availability;

    public void setImage(Vehicle vehicle) {
        Model.setText(vehicle.getModel());
        Brandname.setText(vehicle.getBrand() != null ? vehicle.getBrand().getName() : "N/A");
        MaintenanceStatus.setText(vehicle.getMaintenanceStatus());
        availability.setText(vehicle.getAvailability().toString());
        Lastmaintenance.setText(vehicle.getLastMaintenanceDate() != null ? vehicle.getLastMaintenanceDate().toString() : "N/A");
        InsuranceStart.setText(vehicle.getInsuranceStartDate() != null ? vehicle.getInsuranceStartDate().toString() : "N/A");
        InsuranceEnd.setText(vehicle.getInsuranceEndDate() != null ? vehicle.getInsuranceEndDate().toString() : "N/A");

        if (vehicle.getVehicleImage() != null && !vehicle.getVehicleImage().isEmpty()) {
            try {
                ImageCarr.setImage(new Image(vehicle.getVehicleImage()));
            } catch (Exception e) {
                System.out.println("Erreur chargement image");
            }
        }
    }
}