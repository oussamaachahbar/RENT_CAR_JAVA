package org.team.rentwheels.repositories;

import org.team.rentwheels.models.User;
import java.sql.SQLException;

public interface UserRepository {
    User getUserByEmail(String email) throws SQLException;
    void registerUser(User user) throws SQLException;
    User getUserById(int id) throws SQLException;
}