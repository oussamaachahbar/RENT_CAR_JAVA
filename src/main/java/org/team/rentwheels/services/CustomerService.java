package org.team.rentwheels.services;

import javafx.collections.ObservableList;
import org.team.rentwheels.models.User;
import org.team.rentwheels.models.enums.Role;
import org.team.rentwheels.repositories.CustomerRepository;
import org.team.rentwheels.repositories.implementations.CustomerRepositoryImpl;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService() {
        this.customerRepository = new CustomerRepositoryImpl();
    }

    public void addCustomer(User user) throws SQLException {
        if (customerRepository.doesCustomerExists(user.getEmail())) {
            throw new IllegalArgumentException("Un client avec cet email existe déjà.");
        }
        user.setRole(Role.CUSTOMER);
    }

    public void updateCustomer(int id, User updatedCustomer) throws SQLException {
        customerRepository.updateCustomer(id, updatedCustomer);
    }

    public User getCustomerById(int id) throws SQLException {
        return customerRepository.getCustomerById(id);
    }

    public List<User> getAllCustomers(int agencyId) throws SQLException {
        return customerRepository.getAllCustomers(agencyId);
    }

    public boolean customerAlreadyExists(String email) throws SQLException {
        return customerRepository.doesCustomerExists(email);
    }

    public ObservableList<User> getAllAvailableCustomers(int agencyId) throws SQLException {
        return customerRepository.getAllAvailableCustomers(agencyId);
    }
}