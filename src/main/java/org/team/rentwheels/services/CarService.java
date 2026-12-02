package org.team.rentwheels.services;

import javafx.collections.ObservableList;
import org.team.rentwheels.models.Vehicle;
import org.team.rentwheels.repositories.CarRepository;
import org.team.rentwheels.repositories.implementations.CarRepositoryImpl;

import java.sql.SQLException;
import java.util.List;

public class CarService {
    private final CarRepository carRepository;

    public CarService() {
        this.carRepository = new CarRepositoryImpl();
    }

    public void addCar(Vehicle vehicle) throws SQLException {
        this.carRepository.addCar(vehicle);
    }

    public void deleteCar(int vehicleId) throws SQLException {
        this.carRepository.deleteCar(vehicleId);
    }

    public void updateCar(int vehicleId, Vehicle updatedVehicle) throws SQLException {
        this.carRepository.updateCar(vehicleId, updatedVehicle);
    }

    public Vehicle getCarById(int vehicleId) throws SQLException {
        return this.carRepository.getCarById(vehicleId);
    }

    public List<Vehicle> getAllCars(int agencyId) throws SQLException {
        return this.carRepository.getAllCars(agencyId);
    }

    public ObservableList<Vehicle> getAllAvailableCars(int agencyId) throws SQLException {
        return this.carRepository.getAllAvailableCars(agencyId);
    }
    public ObservableList<Vehicle> getAllAvailableCarsForClient() throws SQLException {
        return carRepository.getAllAvailableVehiclesForClient();
    }
    public int carIdByModel(String plate) throws SQLException {
        return this.carRepository.carIdByModel(plate);
    }

    public Double getCostByCarId(int vehicleId) throws SQLException {
        return carRepository.getCostByCarId(vehicleId);
    }

    public ObservableList<Vehicle> getAllAvailableCarsForClient(int agencyId) throws SQLException {
        return carRepository.getAllAvailableVehiclesForClient(agencyId);
    }
}