package org.team.rentwheels.controllers.car;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.RentWheels;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.controllers.reservation.AddReservationControllerc;
import org.team.rentwheels.models.Brand;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.Vehicle;
import org.team.rentwheels.models.enums.Availability;
import org.team.rentwheels.models.enums.LicenseCategory;
import org.team.rentwheels.models.enums.Role;
import org.team.rentwheels.models.enums.VehicleType;
import org.team.rentwheels.services.CarService;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class CarController implements Initializable {

    @FXML private TableView<Vehicle> TableCar;
    @FXML private TableColumn<Vehicle, Integer> IdCar;
    @FXML private TableColumn<Vehicle, String> NameCar;
    @FXML private TableColumn<Vehicle, String> BrandCar;
    @FXML private TableColumn<Vehicle, String> PlateCar;
    @FXML private TableColumn<Vehicle, VehicleType> TypeCar;
    @FXML private TableColumn<Vehicle, Availability> DisponibilityCar;
    @FXML private TableColumn<Vehicle, LicenseCategory> LicenseCar;
    @FXML private TableColumn<Vehicle, Double> Price;
    @FXML private TableColumn<Vehicle, String> Maintenance;
    @FXML private TableColumn<Vehicle, Void> ActionColumn;

    @FXML private ImageView AddCar;
    @FXML private ImageView UpdateCar;
    @FXML private ImageView SupprimerCar;

    @FXML private TextField searchBar;
    @FXML private ComboBox<String> filterType;
    @FXML private ComboBox<String> filterBrand;
    @FXML private ComboBox<String> filterAvailability;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;

    private final CarService carService = new CarService();
    private final ObservableList<Vehicle> data = FXCollections.observableArrayList();
    private final ObservableList<Vehicle> filteredData = FXCollections.observableArrayList();
    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();
        if (TableCar == null) return;

        if (IdCar != null) IdCar.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        if (NameCar != null) NameCar.setCellValueFactory(new PropertyValueFactory<>("model"));
        if (PlateCar != null) PlateCar.setCellValueFactory(new PropertyValueFactory<>("registrationPlate"));
        if (TypeCar != null) TypeCar.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        if (DisponibilityCar != null) DisponibilityCar.setCellValueFactory(new PropertyValueFactory<>("availability"));
        if (LicenseCar != null) LicenseCar.setCellValueFactory(new PropertyValueFactory<>("requiredLicenseCategory"));
        if (Price != null) Price.setCellValueFactory(new PropertyValueFactory<>("dailyPrice"));
        if (Maintenance != null) Maintenance.setCellValueFactory(new PropertyValueFactory<>("maintenanceStatus"));

        if (BrandCar != null) {
            BrandCar.setCellValueFactory(cellData -> {
                Brand brand = cellData.getValue().getBrand();
                return new SimpleStringProperty(brand != null ? brand.getName() : "N/A");
            });
        }

        if (ActionColumn != null) {
            ActionColumn.setCellFactory(param -> new TableCell<>() {
                private final Button reserveBtn = new Button("Réserver");
                {
                    reserveBtn.setStyle("-fx-background-color: #FFBA83; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;");
                    reserveBtn.setOnAction(event -> {
                        Vehicle vehicle = getTableView().getItems().get(getIndex());
                        openReservationForm(vehicle);
                    });
                }
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        Vehicle vehicle = getTableView().getItems().get(getIndex());
                        if (vehicle.getAvailability() == Availability.Available) {
                            setGraphic(reserveBtn);
                        } else {
                            setGraphic(null);
                        }
                    }
                }
            });
        }

        if (currentUser != null && currentUser.getRole() == Role.CUSTOMER) {
            if (AddCar != null) { AddCar.setVisible(false); AddCar.setManaged(false); }
            if (UpdateCar != null) { UpdateCar.setVisible(false); UpdateCar.setManaged(false); }
            if (SupprimerCar != null) { SupprimerCar.setVisible(false); SupprimerCar.setManaged(false); }
        }

        initFilters();

        if (searchBar != null) searchBar.textProperty().addListener((obs, oldV, newV) -> applyFilters());
        if (filterType != null) filterType.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        if (filterBrand != null) filterBrand.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        if (filterAvailability != null) filterAvailability.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        if (minPriceField != null) minPriceField.textProperty().addListener((obs, oldV, newV) -> applyFilters());
        if (maxPriceField != null) maxPriceField.textProperty().addListener((obs, oldV, newV) -> applyFilters());

        loadVehiclesData();
    }

    private void initFilters() {
        if (filterType != null) {
            filterType.setItems(FXCollections.observableArrayList("", "CAR", "TRUCK"));
        }
        if (filterAvailability != null) {
            filterAvailability.setItems(FXCollections.observableArrayList("", "Available", "Reserved", "Maintenance"));
        }
    }

    private int getAgencyIdFromDatabase(int userId) throws SQLException {
        String sql = "SELECT agency_id FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("agency_id");
            }
        }
        return -1;
    }

    private void loadVehiclesData() {
        data.clear();
        if (currentUser == null) return;

        try {
            int agencyId = currentUser.getAgency() != null
                    ? currentUser.getAgency().getAgencyId()
                    : getAgencyIdFromDatabase(currentUser.getUserId());

            if (agencyId <= 0) {
                System.err.println("❌ Aucune agence pour l'utilisateur " + currentUser.getUserId());
                return;
            }

            if (currentUser.getRole() == Role.CUSTOMER) {
                data.setAll(carService.getAllAvailableCarsForClient(agencyId));
            } else {
                data.setAll(carService.getAllCars(agencyId));
            }

            if (filterBrand != null) {
                ObservableList<String> brands = FXCollections.observableArrayList("");
                for (Vehicle v : data) {
                    if (v.getBrand() != null && !brands.contains(v.getBrand().getName())) {
                        brands.add(v.getBrand().getName());
                    }
                }
                filterBrand.setItems(brands);
            }

            applyFilters();
            System.out.println("✅ Voitures chargées : " + data.size());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void applyFilters() {
        if (filteredData == null) return;
        filteredData.clear();

        String name = (searchBar != null && searchBar.getText() != null) ? searchBar.getText().toLowerCase() : "";
        String type = (filterType != null && filterType.getValue() != null) ? filterType.getValue() : "";
        String brand = (filterBrand != null && filterBrand.getValue() != null) ? filterBrand.getValue() : "";
        String avail = (filterAvailability != null && filterAvailability.getValue() != null) ? filterAvailability.getValue() : "";

        double minPrice = parseDouble(minPriceField);
        double maxPrice = parseDouble(maxPriceField);

        for (Vehicle v : data) {
            if (v.getModel() == null) continue;
            if (!name.isEmpty() && !v.getModel().toLowerCase().contains(name)) continue;
            if (!type.isEmpty() && (v.getVehicleType() == null || !v.getVehicleType().name().equalsIgnoreCase(type))) continue;
            if (!brand.isEmpty() && (v.getBrand() == null || !v.getBrand().getName().equalsIgnoreCase(brand))) continue;
            if (!avail.isEmpty() && (v.getAvailability() == null || !v.getAvailability().name().equalsIgnoreCase(avail))) continue;

            double price = v.getDailyPrice() != null ? v.getDailyPrice().doubleValue() : 0;
            if (minPrice >= 0 && price < minPrice) continue;
            if (maxPrice >= 0 && price > maxPrice) continue;

            filteredData.add(v);
        }
        TableCar.setItems(filteredData);
    }

    private double parseDouble(TextField field) {
        if (field == null || field.getText() == null || field.getText().isEmpty()) return -1;
        try { return Double.parseDouble(field.getText()); } catch (NumberFormatException e) { return -1; }
    }

    private void openReservationForm(Vehicle vehicle) {
        try {
            FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("/fxml/Reservation/addReservationc.fxml"));
            Parent root = loader.load();
            AddReservationControllerc controller = loader.getController();
            controller.setVehicle(vehicle);
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Réserver : " + vehicle.getModel());
            stage.showAndWait();
            loadVehiclesData();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML void AjouterCarAction(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("/fxml/Cars/addCar.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Ajouter un véhicule");
            stage.showAndWait();
            loadVehiclesData();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML void SupprimerCarAction(MouseEvent event) {
        Vehicle selected = TableCar.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer ce véhicule ?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait();
            if (alert.getResult() == ButtonType.YES) {
                try {
                    carService.deleteCar(selected.getVehicleId());
                    loadVehiclesData();
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    @FXML void UpdateCarAction(MouseEvent event) {
        Vehicle selected = TableCar.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("/fxml/Cars/updateCar.fxml"));
                Parent root = loader.load();
                UpdateCarController controller = loader.getController();
                controller.setCar(selected);
                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Modifier le véhicule");
                stage.showAndWait();
                loadVehiclesData();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    @FXML void openImageCar(MouseEvent event) {
        if (event.getClickCount() == 2) {
            Vehicle selected = TableCar.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("/fxml/Cars/imageCar.fxml"));
                    Parent root = loader.load();
                    ImageCarController controller = loader.getController();
                    controller.setImage(selected);
                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Détails du véhicule");
                    stage.show();
                } catch (IOException e) { e.printStackTrace(); }
            }
        }
    }
}