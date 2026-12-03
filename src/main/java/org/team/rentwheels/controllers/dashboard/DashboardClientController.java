package org.team.rentwheels.controllers.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.Document;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.DocumentType;
import org.team.rentwheels.services.DocumentService;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class DashboardClientController implements Initializable {

    @FXML private Label lblMyReservations;
    @FXML private Label lblMyDamages;
    @FXML private Label lblDocumentsStatus;
    @FXML private BarChart<String, Number> clientReservationsChart;

    private final DocumentService documentService = new DocumentService();
    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = LoginController.getCurrentUser();
        if (currentUser != null) {
            loadStats();
            loadChartData();
        }
    }

    private void loadStats() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            String sqlRes = "SELECT COUNT(*) FROM reservations WHERE customer_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlRes)) {
                ps.setInt(1, currentUser.getUserId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) lblMyReservations.setText(String.valueOf(rs.getInt(1)));
            }

            String sqlDamages = "SELECT COUNT(*) FROM damages WHERE customer_id = ? AND payment_status = 'Unpaid'";
            try (PreparedStatement ps = conn.prepareStatement(sqlDamages)) {
                ps.setInt(1, currentUser.getUserId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) lblMyDamages.setText(String.valueOf(rs.getInt(1)));
            }

            Document cin = documentService.getDocumentByUserAndType(currentUser.getUserId(), DocumentType.CIN_PASSPORT);
            Document license = documentService.getDocumentByUserAndType(currentUser.getUserId(), DocumentType.DRIVERS_LICENSE);

            if (cin != null && cin.isVerified() && license != null && license.isVerified()) {
                lblDocumentsStatus.setText("Validés ✅");
                lblDocumentsStatus.setStyle("-fx-font-size: 18px; -fx-text-fill: #2ECC71; -fx-font-weight: bold;");
            } else if (cin != null || license != null) {
                lblDocumentsStatus.setText("En attente ⏳");
                lblDocumentsStatus.setStyle("-fx-font-size: 18px; -fx-text-fill: #F39C12; -fx-font-weight: bold;");
            } else {
                lblDocumentsStatus.setText("Non fournis ❌");
                lblDocumentsStatus.setStyle("-fx-font-size: 18px; -fx-text-fill: #E74C3C; -fx-font-weight: bold;");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadChartData() {
        // On prépare les données pour les 7 derniers jours
        Map<String, Integer> reservationsPerDay = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            reservationsPerDay.put(date.format(formatter), 0);
        }

        String sql = "SELECT reservation_date FROM reservations WHERE customer_id = ? AND reservation_date >= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, currentUser.getUserId());
            ps.setDate(2, java.sql.Date.valueOf(LocalDate.now().minusDays(6)));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                java.sql.Timestamp ts = rs.getTimestamp("reservation_date");
                if (ts != null) {
                    LocalDate date = ts.toLocalDateTime().toLocalDate();
                    String dateStr = date.format(formatter);
                    if (reservationsPerDay.containsKey(dateStr)) {
                        reservationsPerDay.put(dateStr, reservationsPerDay.get(dateStr) + 1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Réservations");

        for (Map.Entry<String, Integer> entry : reservationsPerDay.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        clientReservationsChart.getData().clear();
        clientReservationsChart.getData().add(series);
    }
}