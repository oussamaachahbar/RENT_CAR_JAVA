package org.team.rentwheels.services;

import org.mindrot.jbcrypt.BCrypt;
import org.team.rentwheels.models.User;
import org.team.rentwheels.repositories.UserRepository;
import org.team.rentwheels.repositories.implementations.UserRepositoryImpl;

import java.sql.SQLException;

public class UserService {

    private final UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepositoryImpl();
    }

    public User login(String email, String plainPassword) throws SQLException {
        User user = userRepository.getUserByEmail(email);
        if (user != null && BCrypt.checkpw(plainPassword, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    public void register(User user, String plainPassword) throws SQLException {
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        user.setPasswordHash(hashedPassword);
        userRepository.registerUser(user);
    }

    public User getUserById(int id) throws SQLException {
        return userRepository.getUserById(id);
    }
}