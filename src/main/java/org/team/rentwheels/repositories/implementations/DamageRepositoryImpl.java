package org.team.rentwheels.repositories.implementations;

import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.Damage;
import org.team.rentwheels.models.Reservation;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.Vehicle;
import org.team.rentwheels.models.enums.PaymentStatus;
import org.team.rentwheels.repositories.DamageRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DamageRepositoryImpl implements DamageRepository {

    @Override
    public void addDamage(Damage d) throws SQLException {
        String sql = "INSERT INTO damages (reservation_id, customer_id, vehicle_id, description, amount, damage_date, payment_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getReservation().getReservationId());
            ps.setInt(2, d.getCustomer().getUserId());
            ps.setInt(3, d.getVehicle().getVehicleId());
            ps.setString(4, d.getDescription());
            ps.setBigDecimal(5, d.getAmount());
            ps.setDate(6, Date.valueOf(d.getDamageDate()));
            ps.setString(7, d.getPaymentStatus().name());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Damage> getAllDamagesByAgency(int agencyId) throws SQLException {
        List<Damage> list = new ArrayList<>();
        String sql = "SELECT d.*, u.full_name as customer_name, v.model as vehicle_model " +
                "FROM damages d " +
                "JOIN reservations r ON d.reservation_id = r.reservation_id " +
                "JOIN users u ON d.customer_id = u.user_id " +
                "JOIN vehicles v ON d.vehicle_id = v.vehicle_id " +
                "WHERE r.agency_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, agencyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Damage d = mapDamage(rs);
                // Optionnel : charger les objets liés si nécessaire
                list.add(d);
            }
        }
        return list;
    }

    @Override
    public List<Damage> getAllDamagesByCustomer(int customerId) throws SQLException {
        List<Damage> list = new ArrayList<>();
        String sql = "SELECT * FROM damages WHERE customer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapDamage(rs));
        }
        return list;
    }

    @Override
    public void markAsPaid(int damageId) throws SQLException {
        String sql = "UPDATE damages SET payment_status = 'Paid' WHERE damage_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, damageId);
            ps.executeUpdate();
        }
    }

    @Override
    public Damage getDamageById(int damageId) throws SQLException {
        String sql = "SELECT * FROM damages WHERE damage_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, damageId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapDamage(rs);
        }
        return null;
    }

    private Damage mapDamage(ResultSet rs) throws SQLException {
        Damage d = new Damage();
        d.setDamageId(rs.getInt("damage_id"));
        d.setDescription(rs.getString("description"));
        d.setAmount(rs.getBigDecimal("amount"));
        d.setDamageDate(rs.getDate("damage_date").toLocalDate());
        d.setPaymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")));
        return d;
    }
}