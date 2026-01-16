package mini.projectt.BusReservation.model.trip;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import mini.projectt.BusReservation.enums.TripStatus;
import mini.projectt.BusReservation.enums.TripType;
import mini.projectt.BusReservation.model.audit.BaseAuditEntity;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.bus.Bus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "trips")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Trip extends BaseAuditEntity {

    /* ================= PRIMARY KEY ================= */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ================= RELATIONS ================= */

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bus_id", nullable = false)
    @JsonIgnoreProperties({"trips", "busSeats"})
    private Bus bus;

    @OneToMany(mappedBy = "trip", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Bookings> bookings = new ArrayList<>();

    /**
     * ONE trip → MANY date-based instances
     */
    @OneToMany(
            mappedBy = "trip",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JsonIgnore
    private List<TripInstance> instances = new ArrayList<>();

    /* ================= BASIC DETAILS ================= */

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String destination;

    /* ================= DATE HANDLING ================= */

    /**
     * ONE_TIME trip → travelDate is used
     * DAILY trip   → travelDate MUST be NULL
     */
    @Column(nullable = true)
    private LocalDate travelDate;

    /**
     * DAILY trip only
     */
    @Column(nullable = true)
    private LocalDate startDate;

    @Column(nullable = true)
    private LocalDate endDate;

    /* ================= TIME ================= */

    @Column(nullable = false)
    private LocalTime departureTime;

    @Column(nullable = false)
    private LocalTime arrivalTime;

    /* ================= PRICING ================= */

    @Column(nullable = false)
    private double price;

    /* ================= TYPE & STATUS ================= */

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripType tripType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripStatus status = TripStatus.ACTIVE;

    /* ================= VALIDATION ================= */

    @PrePersist
    @PreUpdate
    private void validateDates() {

        if (tripType == TripType.ONE_TIME) {

            if (travelDate == null) {
                throw new IllegalStateException(
                        "ONE_TIME trip must have travelDate"
                );
            }

            // Clear DAILY fields
            startDate = null;
            endDate = null;
        }

        if (tripType == TripType.DAILY) {

            if (startDate == null || endDate == null) {
                throw new IllegalStateException(
                        "DAILY trip must have startDate and endDate"
                );
            }

            if (startDate.isAfter(endDate)) {
                throw new IllegalStateException(
                        "startDate cannot be after endDate"
                );
            }

            // Clear ONE_TIME field
            travelDate = null;
        }
    }

    /* ================= SEAT HELPERS (SAFE) ================= */

    /**
     * ✅ Get TripInstance for a specific date
     */
    @JsonIgnore
    public TripInstance getInstanceByDate(LocalDate date) {
        if (date == null || instances == null) return null;

        return instances.stream()
                .filter(i -> date.equals(i.getTravelDate()))
                .findFirst()
                .orElse(null);
    }

    /**
     * ✅ SAFE helper (used by services)
     */
    @JsonIgnore
    public int getAvailableSeats(LocalDate date) {
        TripInstance instance = getInstanceByDate(date);
        return instance != null ? instance.getAvailableSeats() : 0;
    }

    /**
     * ✅ SAFE helper (used by services)
     */
    @JsonIgnore
    public int getRemainingSeats(LocalDate date) {
        TripInstance instance = getInstanceByDate(date);
        return instance != null ? instance.getRemainingSeats() : 0;
    }
}
