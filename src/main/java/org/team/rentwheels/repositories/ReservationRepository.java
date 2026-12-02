package org.team.rentwheels.repositories;

import org.team.rentwheels.models.Reservation;
import org.team.rentwheels.models.ReservationDTO;
import java.sql.SQLException;
import java.util.List;

public interface ReservationRepository {
    void addReservation(Reservation reservation) throws SQLException;
    void deleteReservation(int reservationId) throws SQLException;
    void updateReservation(int reservationId, Reservation updatedReservation) throws SQLException;
    Reservation getReservationById(int reservationId) throws SQLException;
    List<Reservation> getAllReservationByCarId(int vehicleId) throws SQLException;
    List<Reservation> getAllReservationByCustomerId(int customerId) throws SQLException;
    List<Reservation> getAllReservationsByAgency(int agencyId) throws SQLException;
    int getTotalNumberOfReservations(int agencyId) throws SQLException;
    double calculateTotalRevenueFromReservations(int agencyId) throws SQLException;
    List<ReservationDTO> getAllConfirmedReservation(int agencyId) throws SQLException;
    List<ReservationDTO> getAllPendingReservation(int agencyId) throws SQLException;
    double calculateTotaleCost(Reservation reservation) throws SQLException;
    int getCarIdByReservation(int reservationId) throws SQLException;
    int getCustomerByReservation(int id) throws SQLException;
    void updateReservationStatus(int id, String status) throws SQLException;
    void markReservationAsPaid(int reservationId) throws SQLException;
}