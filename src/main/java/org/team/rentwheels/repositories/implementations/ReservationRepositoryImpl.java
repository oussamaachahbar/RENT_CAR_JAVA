package org.team.rentwheels.repositories.implementations;

import org.team.rentwheels.DatabaseConnection;
import org.team.rentwheels.models.Reservation;
import org.team.rentwheels.models.ReservationDTO;
import org.team.rentwheels.repositories.ReservationRepository;
import org.team.rentwheels.queries.ReservationQuery;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationRepositoryImpl implements ReservationRepository {

    @Override
    public void addReservation(Reservation r) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.ADD_RESERVATION_QUEY)) {
            ps.setInt(1, r.getCustomer().getUserId());
            ps.setInt(2, r.getAgency().getAgencyId());
            ps.setInt(3, r.getVehicle().getVehicleId());
            ps.setDate(4, Date.valueOf(r.getStartDate()));
            ps.setDate(5, Date.valueOf(r.getEndDate()));
            ps.setBigDecimal(6, r.getAdvancePayment());
            ps.setBigDecimal(7, r.getTotalPrice());
            ps.setString(8, r.getStatus().name());
            ps.setBoolean(9, r.isVerified());
            ps.setBoolean(10, r.isDirectBooking());
            ps.setBoolean(11, r.isPaid());
            ps.executeUpdate();
        }
    }

    @Override
    public void markReservationAsPaid(int reservationId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.MARK_RESERVATION_AS_PAID)) {
            ps.setInt(1, reservationId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Reservation> getAllReservationsByAgency(int agencyId) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name, v.model, v.registration_plate, v.daily_price FROM reservations r JOIN users u ON r.customer_id = u.user_id JOIN vehicles v ON r.vehicle_id = v.vehicle_id WHERE r.agency_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapReservation(rs));
            }
        }
        return list;
    }

    @Override
    public void deleteReservation(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.DELETE_RESERVATION_BY_ID)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateReservation(int id, Reservation r) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.UPDATE_RESERVATION)) {
            ps.setInt(1, r.getVehicle().getVehicleId());
            ps.setInt(2, r.getCustomer().getUserId());
            ps.setDate(3, Date.valueOf(r.getStartDate()));
            ps.setDate(4, Date.valueOf(r.getEndDate()));
            ps.setBigDecimal(5, r.getAdvancePayment());
            ps.setBigDecimal(6, r.getTotalPrice());
            ps.setString(7, r.getStatus().name());
            ps.setBoolean(8, r.isVerified());
            ps.setString(9, r.getRejectionReason());
            ps.setInt(10, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Reservation getReservationById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.GET_RESERVATION_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapReservation(rs);
            }
        }
        return null;
    }

    @Override
    public List<Reservation> getAllReservationByCarId(int vehicleId) throws SQLException {
        return getReservationsByQuery(ReservationQuery.GET_RESERVATIONS_BY_CAR_ID, vehicleId);
    }

    @Override
    public List<Reservation> getAllReservationByCustomerId(int customerId) throws SQLException {
        return getReservationsByQuery(ReservationQuery.GET_RESERVATIONS_BY_CUSTOMER_ID, customerId);
    }

    private List<Reservation> getReservationsByQuery(String query, int param) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapReservation(rs));
            }
        }
        return list;
    }

    @Override
    public int getTotalNumberOfReservations(int agencyId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.GET_TOTAL_NUMBER_OF_RESERVATIONS)) {
            ps.setInt(1, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public double calculateTotalRevenueFromReservations(int agencyId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.CALCULATE_TOTAL_REVENUE_FROM_RESERVATIONS)) {
            ps.setInt(1, agencyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0;
    }

    @Override
    public List<ReservationDTO> getAllConfirmedReservation(int agencyId) throws SQLException {
        return getReservationDTOs(agencyId, "In_Progress");
    }

    @Override
    public List<ReservationDTO> getAllPendingReservation(int agencyId) throws SQLException {
        return getReservationDTOs(agencyId, "Pending");
    }

    private List<ReservationDTO> getReservationDTOs(int agencyId, String status) throws SQLException {
        List<ReservationDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.GET_ALL_RESERVATION_FOR_TABLE_VIEW)) {
            ps.setInt(1, agencyId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReservationDTO dto = new ReservationDTO();
                    dto.setCustomerName(rs.getString("customer_name"));
                    dto.setCarName(rs.getString("model"));
                    dto.setId(rs.getInt("reservation_id"));
                    dto.setReservationDate(rs.getDate("reservation_date"));
                    dto.setStartDate(rs.getDate("start_date"));
                    dto.setEndDate(rs.getDate("end_date"));
                    dto.setAdvancedPrice(rs.getDouble("advance_payment"));
                    list.add(dto);
                }
            }
        }
        return list;
    }

    @Override
    public double calculateTotaleCost(Reservation r) throws SQLException {
        String sql = "SELECT (v.daily_price * DATEDIFF(r.end_date, r.start_date)) - r.advance_payment AS total FROM reservations r JOIN vehicles v ON r.vehicle_id = v.vehicle_id WHERE r.reservation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getReservationId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
            }
        }
        return 0;
    }

    @Override
    public int getCarIdByReservation(int reservationId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.GET_CAR_ID_BY_RESERVATION)) {
            ps.setInt(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public int getCustomerByReservation(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.GET_CUSTOMER_ID_BY_RESERVATION)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public void updateReservationStatus(int id, String status) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(ReservationQuery.UPDATE_RESERVATION_STATUS)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Reservation mapReservation(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setReservationId(rs.getInt("reservation_id"));
        r.setReservationDate(rs.getTimestamp("reservation_date") != null ? rs.getTimestamp("reservation_date").toLocalDateTime() : null);
        r.setStartDate(rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null);
        r.setEndDate(rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null);
        r.setAdvancePayment(rs.getBigDecimal("advance_payment"));
        r.setTotalPrice(rs.getBigDecimal("total_price"));
        r.setVerified(rs.getBoolean("verified"));
        r.setDirectBooking(rs.getBoolean("direct_booking"));
        r.setPaid(rs.getBoolean("is_paid"));

        String statusStr = rs.getString("status");
        try {
            r.setStatus(org.team.rentwheels.models.enums.ReservationStatus.valueOf(statusStr));
        } catch (IllegalArgumentException e) {
            r.setStatus(org.team.rentwheels.models.enums.ReservationStatus.Pending);
        }

        try {
            org.team.rentwheels.models.User customer = new org.team.rentwheels.models.User();
            customer.setUserId(rs.getInt("customer_id"));
            customer.setFullName(rs.getString("full_name"));
            r.setCustomer(customer);

            org.team.rentwheels.models.Vehicle vehicle = new org.team.rentwheels.models.Vehicle();
            vehicle.setVehicleId(rs.getInt("vehicle_id"));
            vehicle.setModel(rs.getString("model"));
            vehicle.setRegistrationPlate(rs.getString("registration_plate"));
            vehicle.setDailyPrice(rs.getBigDecimal("daily_price"));
            r.setVehicle(vehicle);

            org.team.rentwheels.models.Agency agency = new org.team.rentwheels.models.Agency();
            agency.setAgencyId(rs.getInt("agency_id"));
            agency.setName(rs.getString("agency_name"));
            r.setAgency(agency);

        } catch (SQLException e) {
            System.err.println("⚠️ Impossible de charger les détails de la réservation (agency_name) : " + e.getMessage());
        }

        return r;
    }
}