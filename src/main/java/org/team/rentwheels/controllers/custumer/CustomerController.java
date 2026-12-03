package org.team.rentwheels.controllers.custumer;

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
import org.team.rentwheels.models.User;
import org.team.rentwheels.services.CustomerService;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class CustomerController implements Initializable {

    @FXML private TableColumn<User, Integer> IdCostumer;
    @FXML private TableColumn<User, String> NomCustomer;
    @FXML private TableColumn<User, String> PhoneCustomer;
    @FXML private TableColumn<User, String> EmailCustomer;
    @FXML private TableColumn<User, Integer> DamageCountColumn;
    @FXML private TableColumn<User, Boolean> BlockedColumn;

    @FXML private TableView<User> TableCustomer;
    @FXML private ImageView add_brand;
    @FXML private ImageView delete_brand;
    @FXML private ImageView update_brand;
    @FXML private TextField searchBar;

    private final CustomerService customerService = new CustomerService();
    private final ObservableList<User> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        IdCostumer.setCellValueFactory(new PropertyValueFactory<>("userId"));
        NomCustomer.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        PhoneCustomer.setCellValueFactory(new PropertyValueFactory<>("phone"));
        EmailCustomer.setCellValueFactory(new PropertyValueFactory<>("email"));
        DamageCountColumn.setCellValueFactory(new PropertyValueFactory<>("damageCount"));
        BlockedColumn.setCellValueFactory(new PropertyValueFactory<>("blocked"));

        loadCustomersData();

        searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            filterCustomers(newValue);
        });
    }

    private void loadCustomersData() {
        data.clear();
        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null || currentUser.getAgency() == null) return;

        String sql = "SELECT * FROM users WHERE role = 'CUSTOMER' AND agency_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUser.getAgency().getAgencyId());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setPhone(rs.getString("phone"));
                user.setDamageCount(rs.getInt("damage_count"));
                user.setBlocked(rs.getBoolean("blocked"));
                data.add(user);
            }
            TableCustomer.setItems(data);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void filterCustomers(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            TableCustomer.setItems(data);
            return;
        }
        ObservableList<User> filteredList = FXCollections.observableArrayList();
        for (User user : data) {
            if (user.getFullName().toLowerCase().contains(searchText.toLowerCase())) {
                filteredList.add(user);
            }
        }
        TableCustomer.setItems(filteredList);
    }

    @FXML
    void addEvent(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("fxml/Customers/addCustomer.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Ajouter un Client");
            stage.showAndWait();
            loadCustomersData();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void updateEvent(MouseEvent event) {
        User selected = TableCustomer.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(RentWheels.class.getResource("fxml/Customers/updateCustomer.fxml"));
                Parent root = loader.load();
                UpdateCustomerController controller = loader.getController();
                controller.setCustomer(selected);
                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Modifier le Client");
                stage.showAndWait();
                loadCustomersData();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void deleteEvent(MouseEvent event) {
        User selected = TableCustomer.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous retirer ce client de votre liste ?\n(Ses réservations seront conservées)", ButtonType.YES, ButtonType.NO);
            alert.showAndWait();
            if (alert.getResult() == ButtonType.YES) {
                data.remove(selected);
            }
        }
    }

    @FXML
    void refrechEvent(MouseEvent event) {
        loadCustomersData();
    }

    @FXML
    void blockCustomer(MouseEvent event) {
        User selected = TableCustomer.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE users SET blocked = ? WHERE user_id = ?")) {
                ps.setBoolean(1, !selected.isBlocked());
                ps.setInt(2, selected.getUserId());
                ps.executeUpdate();
                loadCustomersData();
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Statut de blocage mis à jour.");
                alert.showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}