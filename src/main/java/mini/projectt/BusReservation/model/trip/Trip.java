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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ---------------- RELATION ---------------- */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_id", nullable = false)
    @JsonIgnoreProperties({"trips", "busSeats"})
    private Bus bus;

    @OneToMany(mappedBy = "trip")
@JsonIgnore
private List<Bookings> bookings;


    /* ---------------- BASIC DETAILS ---------------- */

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String destination;

    // Nullable for DAILY trips
    @Column(nullable = true)
    private LocalDate travelDate;


    @Column(nullable = false)
    private LocalTime departureTime;

    @Column(nullable = false)
    private LocalTime arrivalTime;

    @Column(nullable = false)
    private double price;

    @Column(nullable = false)
    private int availableSeats;

    @Column(nullable = false)
    private int remainingSeats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripType tripType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripStatus status = TripStatus.ACTIVE;

    /* ---------------- SEATS (NO CASCADE) ---------------- */

    @OneToMany(mappedBy = "trip", fetch = FetchType.LAZY)
    private List<TripSeat> seats = new ArrayList<>();

    /* ---------------- BUSINESS METHODS ---------------- */

    public void decrementRemainingSeats(int count) {
        if (count <= 0) return;
        if (remainingSeats >= count) remainingSeats -= count;
        else throw new RuntimeException("❌ Not enough remaining seats");
    }

    public void incrementRemainingSeats(int count) {
        if (count <= 0) return;
        if (remainingSeats + count <= availableSeats) remainingSeats += count;
        else throw new RuntimeException("❌ Remaining seats exceed limit");
    }
}
