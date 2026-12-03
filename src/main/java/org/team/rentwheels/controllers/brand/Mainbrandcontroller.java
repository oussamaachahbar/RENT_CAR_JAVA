package org.team.rentwheels.controllers.brand;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.RentWheels;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Brand;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.Role;
import org.team.rentwheels.services.BrandService;
import org.team.rentwheels.utils.StageManager;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class Mainbrandcontroller implements Initializable {

    @FXML private Text usernametxt;
    @FXML private TableView<Brand> tableView;
    @FXML private TableColumn<Brand, Integer> clId;
    @FXML private TableColumn<Brand, String> clName;
    @FXML private TableColumn<Brand, String> clCountry;
    @FXML private TableColumn<Brand, String> clDescription;
    @FXML private TableColumn<Brand, String> clLogo;
    @FXML private ImageView ImageBrand;

    @FXML private ImageView delete_brand;
    @FXML private ImageView update_brand;
    @FXML private ImageView add_brand;

    @FXML private TextField searchBar;
    @FXML private ComboBox<String> filterCountry;

    private final BrandService brandService = new BrandService();
    private final ObservableList<Brand> data = FXCollections.observableArrayList();
    private final ObservableList<Brand> filteredData = FXCollections.observableArrayList();
    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();
        if (currentUser != null) {
            if (usernametxt != null) usernametxt.setText(currentUser.getFullName());
        }

        if (clId != null) {
            clId.setCellValueFactory(new PropertyValueFactory<>("brandId"));
            clName.setCellValueFactory(new PropertyValueFactory<>("name"));
            clCountry.setCellValueFactory(new PropertyValueFactory<>("country"));
            clDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
            clLogo.setCellValueFactory(new PropertyValueFactory<>("logo"));
        }

        if (currentUser != null && currentUser.getRole() == Role.CUSTOMER) {
            if (add_brand != null) { add_brand.setVisible(false); add_brand.setManaged(false); }
            if (update_brand != null) { update_brand.setVisible(false); update_brand.setManaged(false); }
            if (delete_brand != null) { delete_brand.setVisible(false); delete_brand.setManaged(false); }
        }

        if (searchBar != null) {
            searchBar.textProperty().addListener((obs, oldV, newV) -> applyFilters());
        }
        if (filterCountry != null) {
            filterCountry.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        }

        if (currentUser != null) loadBrands();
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

    private void loadBrands() {
        if (currentUser == null) return;
        try {
            int agencyId = currentUser.getAgency() != null
                    ? currentUser.getAgency().getAgencyId()
                    : getAgencyIdFromDatabase(currentUser.getUserId());

            if (agencyId <= 0) {
                System.err.println("❌ Aucune agence pour l'utilisateur " + currentUser.getUserId());
                return;
            }

            List<Brand> list = brandService.getAllBrands(agencyId);
            data.setAll(list);

            // Remplir pays dans la combo filtre
            if (filterCountry != null) {
                ObservableList<String> countries = FXCollections.observableArrayList("");
                for (Brand b : data) {
                    if (b.getCountry() != null && !countries.contains(b.getCountry())) {
                        countries.add(b.getCountry());
                    }
                }
                filterCountry.setItems(countries);
            }

            applyFilters();
            System.out.println("✅ Marques chargées : " + data.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void applyFilters() {
        filteredData.clear();
        String name = (searchBar != null && searchBar.getText() != null)
                ? searchBar.getText().toLowerCase() : "";
        String country = (filterCountry != null && filterCountry.getValue() != null)
                ? filterCountry.getValue() : "";

        for (Brand b : data) {
            if (!name.isEmpty() && (b.getName() == null || !b.getName().toLowerCase().contains(name))) continue;
            if (!country.isEmpty() && (b.getCountry() == null || !b.getCountry().equalsIgnoreCase(country))) continue;
            filteredData.add(b);
        }
        tableView.setItems(filteredData);
    }

    @FXML void openImageBrand(MouseEvent event) {}
    @FXML void addBrandEvent(MouseEvent event) { }
    @FXML void deleteBrandEvent(MouseEvent event) { }
    @FXML void updateBrandEvent(MouseEvent event) { }
    @FXML void bookingAct(ActionEvent event) {  }
    @FXML void BrandAction(ActionEvent event) {}
    @FXML void DashboardCarAction(ActionEvent event) {}
    @FXML void customerAct(ActionEvent event) {}
    @FXML void logOutAct(ActionEvent event) {}
    @FXML void dashBoardAct(ActionEvent event) { }
    @FXML void logoutEvent(MouseEvent event) {}
    @FXML void dashPaneAction(MouseEvent event) {}
}