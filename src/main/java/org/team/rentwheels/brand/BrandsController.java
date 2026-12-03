package org.team.rentwheels.controllers.brand;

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
import org.team.rentwheels.DatabaseConnection; // Utilisation de votre classe de connexion
import org.team.rentwheels.RentWheels;
import org.team.rentwheels.models.Brand;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class BrandsController implements Initializable {

    @FXML private ImageView add_brand;
    @FXML private TableColumn<Brand, Integer> clId;
    @FXML private TableColumn<Brand, String> clName;
    @FXML private TableColumn<Brand, String> clCountry;
    @FXML private TableColumn<Brand, String> clDescription;
    @FXML private ImageView delete_brand;
    @FXML private TextField searchBar;
    @FXML private TableView<Brand> tableView;
    @FXML private ImageView update_brand;

    private final ObservableList<Brand> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configuration des colonnes
        clId.setCellValueFactory(new PropertyValueFactory<>("brandId"));
        clName.setCellValueFactory(new PropertyValueFactory<>("name"));
        clCountry.setCellValueFactory(new PropertyValueFactory<>("country"));
        clDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        loadBrandsData();
    }

    private void loadBrandsData() {
        data.clear();
        // Note: Dans un vrai projet multi-agence, il faudrait filtrer par agency_id de l'utilisateur connecté
        String sql = "SELECT * FROM brands";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Brand brand = new Brand();
                brand.setBrandId(rs.getInt("brand_id"));
                brand.setName(rs.getString("name"));
                brand.setCountry(rs.getString("country"));
                brand.setLogo(rs.getString("logo"));
                brand.setDescription(rs.getString("description"));
                data.add(brand);
            }
            tableView.setItems(data);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void AddBrandAction(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("fxml/Brand/addBrand.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Ajouter une marque");
            stage.showAndWait(); // Attendre la fermeture pour rafraichir
            loadBrandsData(); // Rafraîchir le tableau
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void UpdateBrandAction(MouseEvent event) {
        Brand selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("fxml/Brand/updateBrand.fxml"));
                Parent root = loader.load();
                UpdateBrandController controller = loader.getController();
                controller.setBrand(selected);

                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Modifier la marque");
                stage.showAndWait();
                loadBrandsData();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner une marque à modifier.");
        }
    }

    @FXML
    void DeleteBrandAction(MouseEvent event) {
        Brand selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // RÈGLE PDF : Interdire la suppression si des véhicules existent
            if (hasVehicles(selected.getBrandId())) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de supprimer cette marque car des véhicules y sont rattachés.");
                return;
            }

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer cette marque ?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait();

            if (alert.getResult() == ButtonType.YES) {
                String sql = "DELETE FROM brands WHERE brand_id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, selected.getBrandId());
                    ps.executeUpdate();
                    loadBrandsData();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean hasVehicles(int brandId) {
        String sql = "SELECT COUNT(*) FROM vehicles WHERE brand_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, brandId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}