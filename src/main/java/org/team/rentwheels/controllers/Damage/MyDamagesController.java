package org.team.rentwheels.controllers.Damage;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Damage;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.PaymentStatus;
import org.team.rentwheels.models.enums.Role;
import org.team.rentwheels.services.DamageService;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class MyDamagesController implements Initializable {

    @FXML private TableView<Damage> damageTable;
    @FXML private TableColumn<Damage, String> colDescription;
    @FXML private TableColumn<Damage, BigDecimal> colAmount;
    @FXML private TableColumn<Damage, LocalDate> colDate;
    @FXML private TableColumn<Damage, PaymentStatus> colStatus;

    @FXML private ImageView pay_damage;
    @FXML private TextField searchBar;
    @FXML private ComboBox<String> filterStatus;
    @FXML private DatePicker filterDateFrom;
    @FXML private DatePicker filterDateTo;
    @FXML private TextField minAmountField;
    @FXML private TextField maxAmountField;

    private final DamageService damageService = new DamageService();
    private final ObservableList<Damage> data = FXCollections.observableArrayList();
    private final ObservableList<Damage> filteredData = FXCollections.observableArrayList();
    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();

        if (damageTable != null) {
            colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
            colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
            colDate.setCellValueFactory(new PropertyValueFactory<>("damageDate"));
            colStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        }

        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            if (pay_damage != null) { pay_damage.setVisible(false); pay_damage.setManaged(false); }
        }

        if (filterStatus != null) {
            filterStatus.setItems(FXCollections.observableArrayList("", "PAID", "PENDING", "UNPAID"));
        }

        if (searchBar != null) searchBar.textProperty().addListener((o, oldV, newV) -> applyFilters());
        if (filterStatus != null) filterStatus.valueProperty().addListener((o, oldV, newV) -> applyFilters());
        if (filterDateFrom != null) filterDateFrom.valueProperty().addListener((o, oldV, newV) -> applyFilters());
        if (filterDateTo != null) filterDateTo.valueProperty().addListener((o, oldV, newV) -> applyFilters());
        if (minAmountField != null) minAmountField.textProperty().addListener((o, oldV, newV) -> applyFilters());
        if (maxAmountField != null) maxAmountField.textProperty().addListener((o, oldV, newV) -> applyFilters());

        loadMyDamages();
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

    private void loadMyDamages() {
        if (currentUser == null) return;
        try {
            List<Damage> list;
            if (currentUser.getRole() == Role.CUSTOMER) {
                list = damageService.getAllDamagesByCustomer(currentUser.getUserId());
            } else {
                int agencyId = currentUser.getAgency() != null
                        ? currentUser.getAgency().getAgencyId()
                        : getAgencyIdFromDatabase(currentUser.getUserId());
                list = damageService.getAllDamagesByAgency(agencyId);
            }
            data.setAll(list);
            applyFilters();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void applyFilters() {
        filteredData.clear();

        String desc = (searchBar != null && searchBar.getText() != null)
                ? searchBar.getText().toLowerCase() : "";
        String status = (filterStatus != null && filterStatus.getValue() != null)
                ? filterStatus.getValue() : "";
        LocalDate from = (filterDateFrom != null) ? filterDateFrom.getValue() : null;
        LocalDate to = (filterDateTo != null) ? filterDateTo.getValue() : null;
        double minAmt = parseDouble(minAmountField);
        double maxAmt = parseDouble(maxAmountField);

        for (Damage d : data) {
            if (!desc.isEmpty() && (d.getDescription() == null || !d.getDescription().toLowerCase().contains(desc))) continue;
            if (!status.isEmpty() && (d.getPaymentStatus() == null || !d.getPaymentStatus().name().equalsIgnoreCase(status))) continue;
            if (from != null && (d.getDamageDate() == null || d.getDamageDate().isBefore(from))) continue;
            if (to != null && (d.getDamageDate() == null || d.getDamageDate().isAfter(to))) continue;

            double amt = d.getAmount() != null ? d.getAmount().doubleValue() : 0;
            if (minAmt >= 0 && amt < minAmt) continue;
            if (maxAmt >= 0 && amt > maxAmt) continue;

            filteredData.add(d);
        }
        damageTable.setItems(filteredData);
    }

    private double parseDouble(TextField field) {
        if (field == null || field.getText() == null || field.getText().isEmpty()) return -1;
        try { return Double.parseDouble(field.getText()); } catch (NumberFormatException e) { return -1; }
    }

    @FXML
    void markAsPaid(MouseEvent event) {
        Damage selected = damageTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (selected.getPaymentStatus() == PaymentStatus.Paid) return;

        try {
            damageService.markAsPaid(selected.getDamageId());
            loadMyDamages();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}