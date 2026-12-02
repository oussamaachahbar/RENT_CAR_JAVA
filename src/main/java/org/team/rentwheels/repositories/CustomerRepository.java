package org.team.rentwheels.repositories;

import javafx.collections.ObservableList;
import org.team.rentwheels.models.User;
import java.sql.SQLException;
import java.util.List;

public interface CustomerRepository {
    void addCustomer(User user) throws SQLException;
    void deleteCustomer(int id) throws SQLException;
    void updateCustomer(int id, User updatedCustomer) throws SQLException;
    User getCustomerById(int id) throws SQLException;
    List<User> getAllCustomers(int agencyId) throws SQLException;
    boolean doesCustomerExists(String email) throws SQLException;
    ObservableList<User> getAllAvailableCustomers(int agencyId) throws SQLException;
}