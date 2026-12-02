package org.team.rentwheels.repositories.implementations;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.Brand;
import org.team.rentwheels.models.Vehicle;
import org.team.rentwheels.models.enums.Availability;
import org.team.rentwheels.models.enums.LicenseCategory;
import org.team.rentwheels.models.enums.VehicleType;
import org.team.rentwheels.repositories.CarRepository;
import org.team.rentwheels.queries.CarQuery;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarRepositoryImpl implements CarRepository {

    @Override
    public void addCar(Vehicle v) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.ADD_CAR_QUERY)) {
            ps.setInt(1, v.getAgency().getAgencyId());
            ps.setInt(2, v.getBrand().getBrandId());
            ps.setString(3, v.getModel());
            ps.setString(4, v.getVehicleType().name());
            ps.setString(5, v.getRegistrationPlate());
            ps.setBigDecimal(6, v.getDailyPrice());
            ps.setString(7, v.getAvailability().name());
            ps.setString(8, v.getVehicleImage());
            ps.setString(9, v.getMaintenanceStatus());
            ps.setDate(10, v.getLastMaintenanceDate() != null ? Date.valueOf(v.getLastMaintenanceDate()) : null);
            ps.setDate(11, v.getInsuranceStartDate() != null ? Date.valueOf(v.getInsuranceStartDate()) : null);
            ps.setDate(12, v.getInsuranceEndDate() != null ? Date.valueOf(v.getInsuranceEndDate()) : null);
            ps.setString(13, v.getRequiredLicenseCategory().name());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteCar(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.DELETE_CAR_BY_ID)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateCar(int id, Vehicle v) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.UPDATE_CAR_BY_ID)) {
            ps.setInt(1, v.getBrand().getBrandId());
            ps.setString(2, v.getModel());
            ps.setString(3, v.getVehicleType().name());
            ps.setString(4, v.getRegistrationPlate());
            ps.setBigDecimal(5, v.getDailyPrice());
            ps.setString(6, v.getAvailability().name());
            ps.setString(7, v.getVehicleImage());
            ps.setString(8, v.getMaintenanceStatus());
            ps.setDate(9, v.getLastMaintenanceDate() != null ? Date.valueOf(v.getLastMaintenanceDate()) : null);
            ps.setDate(10, v.getInsuranceStartDate() != null ? Date.valueOf(v.getInsuranceStartDate()) : null);
            ps.setDate(11, v.getInsuranceEndDate() != null ? Date.valueOf(v.getInsuranceEndDate()) : null);
            ps.setString(12, v.getRequiredLicenseCategory().name());
            ps.setInt(13, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Vehicle getCarById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.GET_CAR_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapVehicle(rs);
            }
        }
        return null;
    }

    @Override
    public List<Vehicle> getAllCars(int agencyId) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.GET_ALL_CARS)) {
            ps.setInt(1, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) vehicles.add(mapVehicle(rs));
            }
        }
        return vehicles;
    }

    @Override
    public ObservableList<Vehicle> getAllAvailableCars(int agencyId) throws SQLException {
        ObservableList<Vehicle> vehicles = FXCollections.observableArrayList();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.GET_ALL_AVAILABLE_CARS)) {
            ps.setInt(1, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) vehicles.add(mapVehicle(rs));
            }
        }
        return vehicles;
    }

    @Override
    public int carIdByModel(String plate) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.GET_CAR_ID_BY_MODEL)) {
            ps.setString(1, plate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public Double getCostByCarId(int vehicleId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CarQuery.GET_COST_BY_CAR_ID)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    @Override
    public ObservableList<Vehicle> getAllAvailableVehiclesForClient(int agencyId) throws SQLException {
        ObservableList<Vehicle> list = FXCollections.observableArrayList();
        String sql = "SELECT v.*, b.name as brand_name FROM vehicles v " +
                "JOIN brands b ON v.brand_id = b.brand_id " +
                "WHERE v.availability = 'Available' AND v.agency_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, agencyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vehicle v = mapVehicle(rs);
                Brand brand = new Brand();
                brand.setBrandId(rs.getInt("brand_id"));
                brand.setName(rs.getString("brand_name"));
                v.setBrand(brand);
                list.add(v);
            }
        }
        return list;
    }
    @Override
    public ObservableList<Vehicle> getAllAvailableVehiclesForClient() throws SQLException {
        ObservableList<Vehicle> list = FXCollections.observableArrayList();
        String sql = "SELECT v.*, b.name as brand_name FROM vehicles v " +
                "JOIN brands b ON v.brand_id = b.brand_id " +
                "WHERE v.availability = 'Available'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vehicle v = mapVehicle(rs);
                Brand brand = new Brand();
                brand.setBrandId(rs.getInt("brand_id"));
                brand.setName(rs.getString("brand_name"));
                v.setBrand(brand);
                list.add(v);
            }
        }
        return list;
    }


    private Vehicle mapVehicle(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setModel(rs.getString("model"));
        v.setVehicleType(VehicleType.valueOf(rs.getString("vehicle_type")));
        v.setRegistrationPlate(rs.getString("registration_plate"));
        v.setDailyPrice(rs.getBigDecimal("daily_price"));
        v.setAvailability(Availability.valueOf(rs.getString("availability")));
        v.setVehicleImage(rs.getString("vehicle_image"));
        v.setMaintenanceStatus(rs.getString("maintenance_status"));
        v.setLastMaintenanceDate(rs.getDate("last_maintenance_date") != null ? rs.getDate("last_maintenance_date").toLocalDate() : null);
        v.setInsuranceStartDate(rs.getDate("insurance_start_date") != null ? rs.getDate("insurance_start_date").toLocalDate() : null);
        v.setInsuranceEndDate(rs.getDate("insurance_end_date") != null ? rs.getDate("insurance_end_date").toLocalDate() : null);
        v.setRequiredLicenseCategory(LicenseCategory.valueOf(rs.getString("required_license_category")));
        return v;
    }
}