package org.team.rentwheels.services;

import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.Damage;
import org.team.rentwheels.models.User;
import org.team.rentwheels.repositories.DamageRepository;
import org.team.rentwheels.repositories.implementations.DamageRepositoryImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class DamageService {
    private final DamageRepository damageRepository = new DamageRepositoryImpl();


    public void addDamage(Damage damage) throws SQLException {
        damageRepository.addDamage(damage);
        incrementDamageCount(damage.getCustomer().getUserId());
    }

    public List<Damage> getAllDamagesByAgency(int agencyId) throws SQLException {
        return damageRepository.getAllDamagesByAgency(agencyId);
    }

    public List<Damage> getAllDamagesByCustomer(int customerId) throws SQLException {
        return damageRepository.getAllDamagesByCustomer(customerId);
    }

    public void markAsPaid(int damageId) throws SQLException {
        damageRepository.markAsPaid(damageId);
    }


    private void incrementDamageCount(int customerId) throws SQLException {
        String sql = "UPDATE users SET damage_count = damage_count + 1 WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
        // Vérification après incrémentation
        checkAndWarnIfLimitReached(customerId);
    }

    private void checkAndWarnIfLimitReached(int customerId) throws SQLException {
        String sql = "SELECT damage_count, full_name FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("damage_count");
                    String name = rs.getString("full_name");
                    if (count >= 10) {
                        System.out.println("ALERTE : Le client " + name + " a atteint " + count + " dommages. Il doit être bloqué.");
                    }
                }
            }
        }
    }
}