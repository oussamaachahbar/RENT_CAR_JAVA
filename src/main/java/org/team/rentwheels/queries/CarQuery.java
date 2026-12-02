package org.team.rentwheels.queries;

public class CarQuery {
    public static final String ADD_CAR_QUERY = "INSERT INTO vehicles (agency_id, brand_id, model, vehicle_type, registration_plate, daily_price, availability, vehicle_image, maintenance_status, last_maintenance_date, insurance_start_date, insurance_end_date, required_license_category) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

    public static final String DELETE_CAR_BY_ID = "DELETE FROM vehicles WHERE vehicle_id=?";

    public static final String GET_CAR_BY_ID = "SELECT v.*, b.name as brand_name FROM vehicles v JOIN brands b ON v.brand_id = b.brand_id WHERE v.vehicle_id=?";

    public static final String GET_ALL_CARS = "SELECT v.*, b.name as brand_name FROM vehicles v JOIN brands b ON v.brand_id = b.brand_id WHERE v.agency_id = ?";

    public static final String GET_ALL_AVAILABLE_CARS = "SELECT v.*, b.name as brand_name FROM vehicles v JOIN brands b ON v.brand_id = b.brand_id WHERE v.availability = 'Available' AND v.agency_id = ?";

    public static final String GET_COST_BY_CAR_ID = "SELECT daily_price FROM vehicles WHERE vehicle_id=?";

    public static final String UPDATE_CAR_BY_ID = "UPDATE vehicles SET brand_id=?, model=?, vehicle_type=?, registration_plate=?, daily_price=?, availability=?, vehicle_image=?, maintenance_status=?, last_maintenance_date=?, insurance_start_date=?, insurance_end_date=?, required_license_category=? WHERE vehicle_id=?";

    public static final String GET_CAR_ID_BY_MODEL = "SELECT vehicle_id FROM vehicles WHERE registration_plate=?";

    public static final String GET_ALL_AVAILABLE_VEHICLES_FOR_CLIENT = "SELECT v.*, b.name as brand_name, a.name as agency_name FROM vehicles v JOIN brands b ON v.brand_id = b.brand_id JOIN agencies a ON v.agency_id = a.agency_id WHERE v.availability = 'Available'";
}