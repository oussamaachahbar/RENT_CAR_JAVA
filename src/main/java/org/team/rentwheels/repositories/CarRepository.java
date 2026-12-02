package org.team.rentwheels.repositories;

import javafx.collections.ObservableList;
import org.team.rentwheels.models.Vehicle;
import java.sql.SQLException;
import java.util.List;

public interface CarRepository {
    void addCar(Vehicle vehicle) throws SQLException;
    void deleteCar(int vehicleId) throws SQLException;
    void updateCar(int vehicleId, Vehicle updatedVehicle) throws SQLException;
    Vehicle getCarById(int vehicleId) throws SQLException;
    List<Vehicle> getAllCars(int agencyId) throws SQLException;
    ObservableList<Vehicle> getAllAvailableCars(int agencyId) throws SQLException;
    int carIdByModel(String plate) throws SQLException;
    Double getCostByCarId(int vehicleId) throws SQLException;

    ObservableList<Vehicle> getAllAvailableVehiclesForClient() throws SQLException;
    ObservableList<Vehicle> getAllAvailableVehiclesForClient(int agencyId) throws SQLException;
}