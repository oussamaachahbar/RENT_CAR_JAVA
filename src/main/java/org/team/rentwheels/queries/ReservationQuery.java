package org.team.rentwheels.queries;

public class ReservationQuery {
    public static final String GET_RESERVATION_BY_ID = "SELECT r.*, u.full_name, v.model, v.registration_plate, v.daily_price, a.name AS agency_name FROM reservations r JOIN users u ON r.customer_id = u.user_id JOIN vehicles v ON r.vehicle_id = v.vehicle_id JOIN agencies a ON a.agency_id = r.agency_id WHERE r.reservation_id = ?";

    public static final String GET_RESERVATIONS_BY_CAR_ID = "SELECT r.*, u.full_name, v.model, v.registration_plate, v.daily_price, a.name AS agency_name FROM reservations r JOIN users u ON r.customer_id = u.user_id JOIN vehicles v ON r.vehicle_id = v.vehicle_id JOIN agencies a ON a.agency_id = r.agency_id WHERE r.vehicle_id = ?";

    public static final String GET_RESERVATIONS_BY_CUSTOMER_ID = "SELECT r.*, u.full_name, v.model, v.registration_plate, v.daily_price, a.name AS agency_name FROM reservations r JOIN users u ON r.customer_id = u.user_id JOIN vehicles v ON r.vehicle_id = v.vehicle_id JOIN agencies a ON a.agency_id = r.agency_id WHERE r.customer_id = ?";

    public static final String GET_RESERVATIONS_BY_AGENCY = "SELECT r.*, u.full_name, v.model, v.registration_plate, v.daily_price, a.name AS agency_name FROM reservations r JOIN users u ON r.customer_id = u.user_id JOIN vehicles v ON r.vehicle_id = v.vehicle_id JOIN agencies a ON a.agency_id = r.agency_id WHERE r.agency_id = ?";

    public static final String GET_COUNT_RESERVATION_BY_CUSTOMER_ID = "SELECT COUNT(*) FROM reservations WHERE customer_id=?";
    public static final String GET_TOTAL_NUMBER_OF_RESERVATIONS = "SELECT COUNT(*) FROM reservations WHERE agency_id = ?";
    public static final String CALCULATE_TOTAL_REVENUE_FROM_RESERVATIONS = "SELECT SUM(total_price) FROM reservations WHERE agency_id = ? AND is_paid = true";
    public static final String ADD_RESERVATION_QUEY = "INSERT INTO reservations (customer_id, agency_id, vehicle_id, start_date, end_date, advance_payment, total_price, status, verified, direct_booking, is_paid) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
    public static final String DELETE_RESERVATION_BY_ID = "DELETE FROM reservations WHERE reservation_id=?";
    public static final String UPDATE_RESERVATION = "UPDATE reservations SET vehicle_id=?, customer_id=?, start_date=?, end_date=?, advance_payment=?, total_price=?, status=?, verified=?, rejection_reason=? WHERE reservation_id=?";
    public static final String UPDATE_RESERVATION_STATUS = "UPDATE reservations SET status=? WHERE reservation_id=?";
    public static final String MARK_RESERVATION_AS_PAID = "UPDATE reservations SET is_paid = true WHERE reservation_id = ?";
    public static final String GET_ALL_RESERVATION_FOR_TABLE_VIEW = "SELECT u.full_name as customer_name, v.model, v.registration_plate, r.reservation_id, r.reservation_date, r.start_date, r.end_date, r.advance_payment, r.status FROM reservations r INNER JOIN vehicles v ON v.vehicle_id = r.vehicle_id INNER JOIN users u ON r.customer_id = u.user_id WHERE r.agency_id = ? AND r.status = ?";
    public static final String GET_CAR_ID_BY_RESERVATION = "SELECT vehicle_id FROM reservations WHERE reservation_id=?";
    public static final String GET_CUSTOMER_ID_BY_RESERVATION = "SELECT customer_id FROM reservations WHERE reservation_id=?";
}