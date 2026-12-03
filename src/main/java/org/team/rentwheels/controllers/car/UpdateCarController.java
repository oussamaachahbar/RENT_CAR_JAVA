package org.team.rentwheels.controllers.car;

import com.jfoenix.controls.JFXButton;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Brand;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.Vehicle;
import org.team.rentwheels.models.enums.Availability;
import org.team.rentwheels.models.enums.VehicleType;

import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class UpdateCarController implements Initializable {

    @FXML private JFXButton AnnulerCarUpdt;
    @FXML private ComboBox<VehicleType> TypeComboBoxUpdt;
    @FXML private ComboBox<Availability> AvailabilityUpdate;
    @FXML private ComboBox<Brand> BrandUpdate;
    @FXML private ImageView ImageCarUpdate;
    @FXML private TextField MaintenanceUpdate;
    @FXML private Label Message;
    @FXML private TextField ModelUpdate;
    @FXML private TextField PlateUpdate;
    @FXML private TextField PrixUpdate;
    @FXML private DatePicker DateMaintenanceUpdate;
    @FXML private DatePicker DebutAssuranceUpdate;
    @FXML private DatePicker FinAssuranceUpdate;
    @FXML private JFXButton SaveCarUpdt;

    private Vehicle vehicleToUpdate;
    private String newImagePath = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        TypeComboBoxUpdt.setItems(FXCollections.observableArrayList(VehicleType.values()));
        AvailabilityUpdate.setItems(FXCollections.observableArrayList(Availability.values()));

        User currentUser = LoginController.getCurrentUser();
        if (currentUser != null && currentUser.getAgency() != null) {
            String sql = "SELECT brand_id, name FROM brands WHERE agency_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, currentUser.getAgency().getAgencyId());
                ResultSet rs = ps.executeQuery();
                ObservableList<Brand> brands = FXCollections.observableArrayList();
                while (rs.next()) {
                    Brand b = new Brand();
                    b.setBrandId(rs.getInt("brand_id"));
                    b.setName(rs.getString("name"));
                    brands.add(b);
                }
                BrandUpdate.setItems(brands);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void ChoisirImageAjouterUpdateAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            newImagePath = file.toURI().toString();
            ImageCarUpdate.setImage(new Image(newImagePath));
        }
    }

    @FXML
    void SaveCarUpdtAction(ActionEvent event) {
        String model = ModelUpdate.getText();
        Brand selectedBrand = BrandUpdate.getValue();
        VehicleType type = TypeComboBoxUpdt.getValue();
        Availability availability = AvailabilityUpdate.getValue();
        String plate = PlateUpdate.getText();
        String priceStr = PrixUpdate.getText();

        if (model.isEmpty() || selectedBrand == null || type == null || availability == null || plate.isEmpty() || priceStr.isEmpty()) {
            Message.setText("Veuillez remplir tous les champs obligatoires.");
            return;
        }

        String sql;
        if (newImagePath != null) {
            sql = "UPDATE vehicles SET brand_id=?, model=?, vehicle_type=?, registration_plate=?, daily_price=?, availability=?, vehicle_image=?, maintenance_status=?, last_maintenance_date=?, insurance_start_date=?, insurance_end_date=? WHERE vehicle_id=?";
        } else {
            sql = "UPDATE vehicles SET brand_id=?, model=?, vehicle_type=?, registration_plate=?, daily_price=?, availability=?, maintenance_status=?, last_maintenance_date=?, insurance_start_date=?, insurance_end_date=? WHERE vehicle_id=?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            ps.setInt(i++, selectedBrand.getBrandId());
            ps.setString(i++, model);
            ps.setString(i++, type.name());
            ps.setString(i++, plate);
            ps.setBigDecimal(i++, new java.math.BigDecimal(priceStr));
            ps.setString(i++, availability.name());
            if (newImagePath != null) ps.setString(i++, newImagePath);
            ps.setString(i++, MaintenanceUpdate.getText());
            ps.setDate(i++, DateMaintenanceUpdate.getValue() != null ? java.sql.Date.valueOf(DateMaintenanceUpdate.getValue()) : null);
            ps.setDate(i++, DebutAssuranceUpdate.getValue() != null ? java.sql.Date.valueOf(DebutAssuranceUpdate.getValue()) : null);
            ps.setDate(i++, FinAssuranceUpdate.getValue() != null ? java.sql.Date.valueOf(FinAssuranceUpdate.getValue()) : null);
            ps.setInt(i, vehicleToUpdate.getVehicleId());

            ps.executeUpdate();
            ((Stage) Message.getScene().getWindow()).close();
        } catch (SQLException e) {
            e.printStackTrace();
            Message.setText("Erreur : " + e.getMessage());
        }
    }

    public void setCar(Vehicle vehicle) {
        this.vehicleToUpdate = vehicle;
        ModelUpdate.setText(vehicle.getModel());
        TypeComboBoxUpdt.setValue(vehicle.getVehicleType());
        AvailabilityUpdate.setValue(vehicle.getAvailability());
        MaintenanceUpdate.setText(vehicle.getMaintenanceStatus());
        PlateUpdate.setText(vehicle.getRegistrationPlate());
        PrixUpdate.setText(vehicle.getDailyPrice().toString());
        DateMaintenanceUpdate.setValue(vehicle.getLastMaintenanceDate());
        DebutAssuranceUpdate.setValue(vehicle.getInsuranceStartDate());
        FinAssuranceUpdate.setValue(vehicle.getInsuranceEndDate());

        if (vehicle.getBrand() != null) {
            for (Brand b : BrandUpdate.getItems()) {
                if (b.getBrandId() == vehicle.getBrand().getBrandId()) {
                    BrandUpdate.setValue(b);
                    break;
                }
            }
        }

        if (vehicle.getVehicleImage() != null && !vehicle.getVehicleImage().isEmpty()) {
            ImageCarUpdate.setImage(new Image(vehicle.getVehicleImage()));
        }
    }

    @FXML
    void AnnulerCarUpdtAction(ActionEvent event) {
        ((Stage) AnnulerCarUpdt.getScene().getWindow()).close();
    }
}