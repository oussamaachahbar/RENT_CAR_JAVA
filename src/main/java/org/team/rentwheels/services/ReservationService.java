package org.team.rentwheels.services;

import org.team.rentwheels.exceptions.CarNotAvailableException;
import org.team.rentwheels.exceptions.InsuranceCarException;
import org.team.rentwheels.models.Reservation;
import org.team.rentwheels.models.ReservationDTO;
import org.team.rentwheels.models.Vehicle;
import org.team.rentwheels.models.enums.Availability;
import org.team.rentwheels.models.enums.ReservationStatus;
import org.team.rentwheels.repositories.ReservationRepository;
import org.team.rentwheels.repositories.implementations.ReservationRepositoryImpl;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final CarService carService;
    private final UserService userService;

    public ReservationService() {
        this.reservationRepository = new ReservationRepositoryImpl();
        this.carService = new CarService();
        this.userService = new UserService();
    }

    public void addReservation(Reservation reservation) throws SQLException, CarNotAvailableException, InsuranceCarException {
        if (reservation.getCustomer().isBlocked()) {
            throw new IllegalStateException("Ce client est bloqué et ne peut pas réserver.");
        }
        if (reservation.getCustomer().getDamageCount() >= 10) {
            throw new IllegalStateException("Le client a atteint 10 dommages et doit être bloqué.");
        }
        if (!isCarAvailableForReservation(reservation.getVehicle().getVehicleId(),
                Date.valueOf(reservation.getStartDate()),
                Date.valueOf(reservation.getEndDate()))) {
            throw new CarNotAvailableException("Le véhicule n'est pas disponible pour cette période.");
        }
        Vehicle vehicle = carService.getCarById(reservation.getVehicle().getVehicleId());
        if (vehicle.getInsuranceEndDate() != null && reservation.getEndDate().isAfter(vehicle.getInsuranceEndDate())) {
            throw new InsuranceCarException("L'assurance du véhicule expire avant la fin de la réservation.");
        }
        reservation.setStatus(ReservationStatus.Pending);
        reservation.setVerified(true);
        reservationRepository.addReservation(reservation);
    }

    public void markReservationAsPaid(int reservationId) throws SQLException {
        reservationRepository.markReservationAsPaid(reservationId);
    }

    public void deleteReservation(int reservationId) throws SQLException { reservationRepository.deleteReservation(reservationId); }
    public void updateReservation(int reservationId, Reservation updatedReservation) throws SQLException { reservationRepository.updateReservation(reservationId, updatedReservation); }

    public void acceptReservation(int reservationId) throws SQLException {
        Reservation reservation = getReservationById(reservationId);
        if (reservation == null || reservation.getStatus() != ReservationStatus.Pending) {
            throw new IllegalStateException("Seules les réservations en attente peuvent être acceptées.");
        }
        reservationRepository.updateReservationStatus(reservationId, ReservationStatus.In_Progress.name());
        carService.updateCar(reservation.getVehicle().getVehicleId(),
                updateVehicleAvailability(reservation.getVehicle(), "Reserved"));
    }

    public void rejectReservation(int reservationId, String reason) throws SQLException {
        Reservation reservation = getReservationById(reservationId);
        if (reservation == null || reservation.getStatus() != ReservationStatus.Pending) {
            throw new IllegalStateException("Seules les réservations en attente peuvent être rejetées.");
        }
        reservation.setRejectionReason(reason);
        reservationRepository.updateReservation(reservationId, reservation);
        reservationRepository.updateReservationStatus(reservationId, ReservationStatus.Rejected.name());
    }

    private Vehicle updateVehicleAvailability(Vehicle vehicle, String availabilityStr) {
        vehicle.setAvailability(Availability.valueOf(availabilityStr));
        return vehicle;
    }

    public void finishReservation(int reservationId) throws SQLException {
        Reservation reservation = getReservationById(reservationId);
        if (reservation == null || reservation.getStatus() != ReservationStatus.In_Progress) {
            throw new IllegalStateException("Seules les réservations en cours peuvent être terminées.");
        }
        reservationRepository.updateReservationStatus(reservationId, ReservationStatus.Finished.name());
        Vehicle vehicle = carService.getCarById(reservation.getVehicle().getVehicleId());
        vehicle.setAvailability(Availability.Available);
        carService.updateCar(vehicle.getVehicleId(), vehicle);
    }

    private boolean isCarAvailableForReservation(int vehicleId, Date startDate, Date endDate) throws SQLException {
        List<Reservation> reservations = getAllReservationByCarId(vehicleId);
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.In_Progress || r.getStatus() == ReservationStatus.Pending) {
                if (doDatesOverLap(startDate, endDate, Date.valueOf(r.getStartDate()), Date.valueOf(r.getEndDate()))) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean doDatesOverLap(Date startDate1, Date endDate1, Date startDate2, Date endDate2) {
        return startDate1.before(endDate2) && startDate2.before(endDate1);
    }

    public Reservation getReservationById(int reservationId) throws SQLException { return reservationRepository.getReservationById(reservationId); }
    public List<Reservation> getAllReservationByCarId(int vehicleId) throws SQLException { return reservationRepository.getAllReservationByCarId(vehicleId); }
    public List<Reservation> getAllReservationByCustomerId(int customerId) throws SQLException { return reservationRepository.getAllReservationByCustomerId(customerId); }
    public int getTotalNumberOfReservations(int agencyId) throws SQLException { return reservationRepository.getTotalNumberOfReservations(agencyId); }
    public double calculateTotalRevenueFromReservations(int agencyId) throws SQLException { return reservationRepository.calculateTotalRevenueFromReservations(agencyId); }
    public List<ReservationDTO> getAllConfirmedReservation(int agencyId) throws SQLException { return reservationRepository.getAllConfirmedReservation(agencyId); }
    public List<ReservationDTO> getAllPendingReservation(int agencyId) throws SQLException { return reservationRepository.getAllPendingReservation(agencyId); }
    public double calculateTotaleCost(Reservation reservation) throws SQLException { return reservationRepository.calculateTotaleCost(reservation); }
    public int getCarIdByReservation(int reservationId) throws SQLException { return reservationRepository.getCarIdByReservation(reservationId); }
    public int getCustomerByReservation(int id) throws SQLException { return reservationRepository.getCustomerByReservation(id); }
    public void updateReservationStatus(int id, String status) throws SQLException { reservationRepository.updateReservationStatus(id, status); }
    public List<Reservation> getReservationsByCustomer(int customerId) throws SQLException { return getAllReservationByCustomerId(customerId); }
    public List<Reservation> getReservationsByAgency(int agencyId) throws SQLException { return reservationRepository.getAllReservationsByAgency(agencyId); }
}