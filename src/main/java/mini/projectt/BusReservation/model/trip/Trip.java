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

    @Column(nullable = true)
    private LocalDate travelDate;   // ONE_TIME only

    @Column(nullable = true)
    private LocalDate startDate;    // DAILY only

    @Column(nullable = true)
    private LocalDate endDate;      // DAILY only

    /* ================= TIME ================= */

    @Column(nullable = false)
    private LocalTime departureTime;

    @Column(nullable = false)
    private LocalTime arrivalTime;

    /* ================= PRICING ================= */

    @Column(nullable = false)
    private double price;

    /* ================= SEATS (🔥 REQUIRED) ================= */

    @Column(name = "available_seats", nullable = false)
    private int availableSeats;

    @Column(name = "remaining_seats", nullable = false)
    private int remainingSeats;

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

            travelDate = null;
        }
    }

    /* ================= SAFE HELPERS ================= */

    @JsonIgnore
    public TripInstance getInstanceByDate(LocalDate date) {
        if (date == null || instances == null) return null;

        return instances.stream()
                .filter(i -> date.equals(i.getTravelDate()))
                .findFirst()
                .orElse(null);
    }

    @JsonIgnore
    public int getAvailableSeats(LocalDate date) {
        TripInstance instance = getInstanceByDate(date);
        return instance != null ? instance.getAvailableSeats() : 0;
    }

    @JsonIgnore
    public int getRemainingSeats(LocalDate date) {
        TripInstance instance = getInstanceByDate(date);
        return instance != null ? instance.getRemainingSeats() : 0;
    }
}
