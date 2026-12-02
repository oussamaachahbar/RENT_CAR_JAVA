package org.team.rentwheels.repositories.implementations;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.Role;
import org.team.rentwheels.repositories.CustomerRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepositoryImpl implements CustomerRepository {

    @Override
    public void addCustomer(User user) throws SQLException {
    }

    @Override
    public void deleteCustomer(int id) throws SQLException {
    }

    @Override
    public void updateCustomer(int id, User updatedCustomer) throws SQLException {
        String sql = "UPDATE users SET full_name=?, email=?, phone=? WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, updatedCustomer.getFullName());
            ps.setString(2, updatedCustomer.getEmail());
            ps.setString(3, updatedCustomer.getPhone());
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    @Override
    public User getCustomerById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id=? AND role='CUSTOMER'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        }
        return null;
    }

    @Override
    public List<User> getAllCustomers(int agencyId) throws SQLException {
        List<User> customers = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role='CUSTOMER' AND agency_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) customers.add(mapUser(rs));
            }
        }
        return customers;
    }

    @Override
    public boolean doesCustomerExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public ObservableList<User> getAllAvailableCustomers(int agencyId) throws SQLException {
        return FXCollections.observableArrayList(getAllCustomers(agencyId));
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setDamageCount(rs.getInt("damage_count"));
        user.setBlocked(rs.getBoolean("blocked"));
        return user;
    }
}