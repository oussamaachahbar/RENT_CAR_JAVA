package org.team.rentwheels.controllers.Damage;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Damage;
import org.team.rentwheels.models.User;
import org.team.rentwheels.services.DamageService;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class DamageController implements Initializable {

    @FXML private TableView<Damage> damageTable;
    @FXML private TableColumn<Damage, String> colDescription;
    @FXML private TableColumn<Damage, BigDecimal> colAmount;
    @FXML private TableColumn<Damage, java.time.LocalDate> colDate;
    @FXML private TableColumn<Damage, String> colStatus;

    private final DamageService damageService = new DamageService();
    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();

        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("damageDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));

        loadDamages();
    }

    private void loadDamages() {
        if (currentUser == null || currentUser.getAgency() == null) return;
        try {
            List<Damage> list = damageService.getAllDamagesByAgency(currentUser.getAgency().getAgencyId());
            damageTable.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void markAsPaid() {
        Damage selected = damageTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                damageService.markAsPaid(selected.getDamageId());
                loadDamages();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}