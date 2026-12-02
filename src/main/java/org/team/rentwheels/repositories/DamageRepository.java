package org.team.rentwheels.repositories;

import org.team.rentwheels.models.Damage;
import java.sql.SQLException;
import java.util.List;

public interface DamageRepository {
    void addDamage(Damage damage) throws SQLException;
    List<Damage> getAllDamagesByAgency(int agencyId) throws SQLException;
    List<Damage> getAllDamagesByCustomer(int customerId) throws SQLException;
    void markAsPaid(int damageId) throws SQLException;
    Damage getDamageById(int damageId) throws SQLException;
}