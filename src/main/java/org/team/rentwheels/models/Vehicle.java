package org.team.rentwheels.models;

import jakarta.persistence.*;
import org.team.rentwheels.models.enums.Availability;
import org.team.rentwheels.models.enums.LicenseCategory;
import org.team.rentwheels.models.enums.VehicleType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vehicle_id")
    private Integer vehicleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Column(name = "model", nullable = false, length = 120)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    private VehicleType vehicleType;

    @Column(name = "registration_plate", nullable = false, unique = true, length = 40)
    private String registrationPlate;

    @Column(name = "daily_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability", nullable = false)
    private Availability availability = Availability.Available;

    @Column(name = "vehicle_image", length = 500)
    private String vehicleImage;

    @Column(name = "maintenance_status", length = 50)
    private String maintenanceStatus = "OK";

    @Column(name = "last_maintenance_date")
    private LocalDate lastMaintenanceDate;

    @Column(name = "insurance_start_date")
    private LocalDate insuranceStartDate;

    @Column(name = "insurance_end_date")
    private LocalDate insuranceEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "required_license_category", nullable = false)
    private LicenseCategory requiredLicenseCategory;

    @OneToMany(mappedBy = "vehicle")
    private List<Reservation> reservations;

    @OneToMany(mappedBy = "vehicle")
    private List<Damage> damages;

    // Getters et Setters
    public Integer getVehicleId() { return vehicleId; }
    public void setVehicleId(Integer vehicleId) { this.vehicleId = vehicleId; }
    public Agency getAgency() { return agency; }
    public void setAgency(Agency agency) { this.agency = agency; }
    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }
    public String getRegistrationPlate() { return registrationPlate; }
    public void setRegistrationPlate(String registrationPlate) { this.registrationPlate = registrationPlate; }
    public BigDecimal getDailyPrice() { return dailyPrice; }
    public void setDailyPrice(BigDecimal dailyPrice) { this.dailyPrice = dailyPrice; }
    public Availability getAvailability() { return availability; }
    public void setAvailability(Availability availability) { this.availability = availability; }
    public String getVehicleImage() { return vehicleImage; }
    public void setVehicleImage(String vehicleImage) { this.vehicleImage = vehicleImage; }
    public String getMaintenanceStatus() { return maintenanceStatus; }
    public void setMaintenanceStatus(String maintenanceStatus) { this.maintenanceStatus = maintenanceStatus; }
    public LocalDate getLastMaintenanceDate() { return lastMaintenanceDate; }
    public void setLastMaintenanceDate(LocalDate lastMaintenanceDate) { this.lastMaintenanceDate = lastMaintenanceDate; }
    public LocalDate getInsuranceStartDate() { return insuranceStartDate; }
    public void setInsuranceStartDate(LocalDate insuranceStartDate) { this.insuranceStartDate = insuranceStartDate; }
    public LocalDate getInsuranceEndDate() { return insuranceEndDate; }
    public void setInsuranceEndDate(LocalDate insuranceEndDate) { this.insuranceEndDate = insuranceEndDate; }
    public LicenseCategory getRequiredLicenseCategory() { return requiredLicenseCategory; }
    public void setRequiredLicenseCategory(LicenseCategory requiredLicenseCategory) { this.requiredLicenseCategory = requiredLicenseCategory; }
    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
    public List<Damage> getDamages() { return damages; }
    public void setDamages(List<Damage> damages) { this.damages = damages; }
}
