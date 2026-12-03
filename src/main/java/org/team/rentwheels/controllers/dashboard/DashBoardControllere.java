package org.team.rentwheels.controllers.dashboard;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.controllers.login.LoginController;
import org.team.rentwheels.models.User;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DashBoardControllere implements Initializable {

    @FXML private Label lblTotalRevenue;
    @FXML private Label lblAvailableVehicles;
    @FXML private Label lblRegisteredCustomers;
    @FXML private Label lblGlobalReservations;
    @FXML private Label lblRecordedDamages;

    @FXML private PieChart pieVehicleDistribution;

    @FXML private TableView<ReservationRow> recentReservationsTable;
    @FXML private TableColumn<ReservationRow, String> colCustomer;
    @FXML private TableColumn<ReservationRow, String> colVehicle;
    @FXML private TableColumn<ReservationRow, String> colDates;
    @FXML private TableColumn<ReservationRow, String> colAdvance;

    private int agencyId = -1;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        User currentUser = LoginController.getCurrentUser();

        if (currentUser != null) {
            try {
                if (currentUser.getAgency() != null) {
                    agencyId = currentUser.getAgency().getAgencyId();
                } else {
                    String sql = "SELECT agency_id FROM users WHERE user_id = ?";
                    try (Connection conn = DatabaseConnection.getConnection();
                         PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, currentUser.getUserId());
                        ResultSet rs = ps.executeQuery();
                        if (rs.next()) agencyId = rs.getInt("agency_id");
                    }
                }

                System.out.println("🔍 DEBUG - ID de l'agence chargée : " + agencyId);

                if (agencyId > 0) {
                    configurerTableau();
                    loadKpiData();
                    loadPieChartData();
                    loadRecentReservations();
                } else {
                    System.err.println("❌ Impossible de charger les données : Aucune agence trouvée.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void configurerTableau() {
        colCustomer.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().customerName));
        colVehicle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().vehicleName));
        colDates.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().dates));
        colAdvance.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().advance));
    }

    private void loadKpiData() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            String sqlRevenue = "SELECT SUM(advance_payment) FROM reservations WHERE agency_id = ? AND status IN ('In_Progress', 'Finished')";
            try (PreparedStatement ps = conn.prepareStatement(sqlRevenue)) {
                ps.setInt(1, agencyId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    BigDecimal revenue = rs.getBigDecimal(1);
                    lblTotalRevenue.setText((revenue != null ? revenue.toString() : "0") + " DH");
                    System.out.println("💰 Revenu : " + revenue);
                }
            }

            String sqlAvailable = "SELECT COUNT(*) FROM vehicles WHERE agency_id = ? AND availability = 'Available'";
            try (PreparedStatement ps = conn.prepareStatement(sqlAvailable)) {
                ps.setInt(1, agencyId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    lblAvailableVehicles.setText(String.valueOf(rs.getInt(1)));
                    System.out.println("🚗 Véhicules dispo : " + rs.getInt(1));
                }
            }

            String sqlCustomers = "SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER' AND agency_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCustomers)) {
                ps.setInt(1, agencyId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    lblRegisteredCustomers.setText(String.valueOf(rs.getInt(1)));
                    System.out.println("👤 Clients : " + rs.getInt(1));
                }
            }

            String sqlReservations = "SELECT COUNT(*) FROM reservations WHERE agency_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlReservations)) {
                ps.setInt(1, agencyId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    lblGlobalReservations.setText(String.valueOf(rs.getInt(1)));
                    System.out.println("📅 Réservations : " + rs.getInt(1));
                }
            }

            String sqlDamages = "SELECT COUNT(*), COALESCE(SUM(amount), 0) FROM damages d " +
                    "JOIN reservations r ON d.reservation_id = r.reservation_id " +
                    "WHERE r.agency_id = ? AND d.payment_status = 'Unpaid'";
            try (PreparedStatement ps = conn.prepareStatement(sqlDamages)) {
                ps.setInt(1, agencyId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int count = rs.getInt(1);
                    BigDecimal unpaid = rs.getBigDecimal(2);
                    lblRecordedDamages.setText(count + " (" + (unpaid != null ? unpaid.toString() : "0") + " DH)");
                    System.out.println("⚠️ Dommages : " + count);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL KPI : " + e.getMessage());
        }
    }

    private void loadPieChartData() {
        int available = 0, reserved = 0, maintenance = 0;
        String sql = "SELECT availability, COUNT(*) as count FROM vehicles WHERE agency_id = ? GROUP BY availability";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, agencyId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String status = rs.getString("availability");
                int count = rs.getInt("count");
                if ("Available".equals(status)) available = count;
                else if ("Reserved".equals(status)) reserved = count;
                else if ("Maintenance".equals(status)) maintenance = count;
            }

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                    new PieChart.Data("Disponibles", available),
                    new PieChart.Data("Réservés", reserved),
                    new PieChart.Data("Maintenance", maintenance)
            );
            pieVehicleDistribution.setData(pieData);

        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL Graphique : " + e.getMessage());
        }
    }

    private void loadRecentReservations() {
        ObservableList<ReservationRow> data = FXCollections.observableArrayList();

        String sql = "SELECT u.full_name, v.model, v.registration_plate, r.start_date, r.end_date, r.advance_payment " +
                "FROM reservations r " +
                "JOIN users u ON r.customer_id = u.user_id " +
                "JOIN vehicles v ON r.vehicle_id = v.vehicle_id " +
                "WHERE r.agency_id = ? " +
                "ORDER BY r.reservation_id DESC LIMIT 5";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, agencyId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String name = rs.getString("full_name");
                String model = rs.getString("model") + " (" + rs.getString("registration_plate") + ")";
                String dates = rs.getDate("start_date") + " au " + rs.getDate("end_date");
                String advance = rs.getBigDecimal("advance_payment") + " DH";

                data.add(new ReservationRow(name, model, dates, advance));
            }
            recentReservationsTable.setItems(data);
            System.out.println("✅ Réservations récentes chargées : " + data.size());

        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL Top 5 : " + e.getMessage());
        }
    }

    public static class ReservationRow {
        public String customerName;
        public String vehicleName;
        public String dates;
        public String advance;

        public ReservationRow(String c, String v, String d, String a) {
            this.customerName = c;
            this.vehicleName = v;
            this.dates = d;
            this.advance = a;
        }
    }
}