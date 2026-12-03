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
import org.team.rentwheels.models.enums.Availability;
import org.team.rentwheels.models.enums.LicenseCategory;
import org.team.rentwheels.models.enums.VehicleType;

import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class AddCarController implements Initializable {

    @FXML private JFXButton AnnulerCar;
    @FXML private ComboBox<VehicleType> TypeComboBox;
    @FXML private ComboBox<Availability> AvailabilityComboBox;
    @FXML private ComboBox<Brand> BrandCar;
    @FXML private Button ChoisirImageAjouter;
    @FXML private DatePicker DateMaintenance;
    @FXML private DatePicker DebutAssurance;
    @FXML private DatePicker FinAssurance;
    @FXML private ImageView ImageCar;
    @FXML private TextField MaintenanceField;
    @FXML private Label Message;
    @FXML private TextField Model;
    @FXML private TextField RegistrationPlate;
    @FXML private TextField Prix;
    @FXML private JFXButton SaveCar;

    private String imagePath = "";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        TypeComboBox.setItems(FXCollections.observableArrayList(VehicleType.values()));
        AvailabilityComboBox.setItems(FXCollections.observableArrayList(Availability.values()));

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
                BrandCar.setItems(brands);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void ChoisirImageAjouterAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            imagePath = file.toURI().toString();
            ImageCar.setImage(new Image(imagePath));
        }
    }

    @FXML
    void SaveCarAction(ActionEvent event) {
        String model = Model.getText();
        Brand selectedBrand = BrandCar.getValue();
        VehicleType type = TypeComboBox.getValue();
        Availability availability = AvailabilityComboBox.getValue();
        String maintenance = MaintenanceField.getText();
        LocalDate dateMaintenance = DateMaintenance.getValue();
        LocalDate debutAssurance = DebutAssurance.getValue();
        LocalDate finAssurance = FinAssurance.getValue();
        String plate = RegistrationPlate.getText();
        String priceStr = Prix.getText();

        if (model.isEmpty() || selectedBrand == null || type == null || availability == null || plate.isEmpty() || priceStr.isEmpty()) {
            Message.setText("Veuillez remplir tous les champs obligatoires.");
            return;
        }

        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null || currentUser.getAgency() == null) return;

        LicenseCategory requiredLicense = (type == VehicleType.Car) ? LicenseCategory.B : LicenseCategory.C;

        String sql = "INSERT INTO vehicles (agency_id, brand_id, model, vehicle_type, registration_plate, daily_price, availability, vehicle_image, maintenance_status, last_maintenance_date, insurance_start_date, insurance_end_date, required_license_category) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getAgency().getAgencyId());
            ps.setInt(2, selectedBrand.getBrandId());
            ps.setString(3, model);
            ps.setString(4, type.name());
            ps.setString(5, plate);
            ps.setBigDecimal(6, new java.math.BigDecimal(priceStr));
            ps.setString(7, availability.name());
            ps.setString(8, imagePath);
            ps.setString(9, maintenance.isEmpty() ? "OK" : maintenance);
            ps.setDate(10, dateMaintenance != null ? java.sql.Date.valueOf(dateMaintenance) : null);
            ps.setDate(11, debutAssurance != null ? java.sql.Date.valueOf(debutAssurance) : null);
            ps.setDate(12, finAssurance != null ? java.sql.Date.valueOf(finAssurance) : null);
            ps.setString(13, requiredLicense.name());

            ps.executeUpdate();
            ((Stage) Message.getScene().getWindow()).close();
        } catch (SQLException e) {
            e.printStackTrace();
            Message.setText("Erreur: " + e.getMessage());
        }
    }

    @FXML
    void AnnulerCarAction(ActionEvent event) {
        ((Stage) AnnulerCar.getScene().getWindow()).close();
    }
}