package mini.projectt.BusReservation.model.booking;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripInstance;
import mini.projectt.BusReservation.model.trip.TripSeat;


@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bookings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_seat_id", nullable = false)
    private TripSeat tripSeat;

  @ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "trip_id", nullable = false)
@JsonIgnore
private Trip trip;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "booking_code", unique = true, nullable = false)
    private String bookingCode;

    @Column(nullable = false)
    private String status = "BOOKED";

    @Column(name = "booking_time", nullable = false)
    private LocalDateTime bookingTime;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "cancel_time")
    private LocalDateTime cancelTime;

    @Column(name = "cancel_date")
    private LocalDate cancelDate;

    @Column(name = "travel_date", nullable = false)
    private LocalDate travelDate;

    @Column(name = "from_location")
    private String fromLocation;

    @Column(name = "to_location")
    private String toLocation;

    @Column(name = "departure_time")
    private LocalDateTime departureTime;

    @Column(name = "arrival_time")
    private LocalDateTime arrivalTime;

    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Column(nullable = false)
    private Double price;

    @Column(name = "passenger_gender", nullable = false)
    private String passengerGender;

    // ✅ Hold / gender snapshot fields
    @Column(name = "hold_user_id_snapshot")
    private Long holdUserIdSnapshot;

    @Column(name = "gender_hold_snapshot")
    private String genderHoldSnapshot;

    @Column(name = "cancel_reason")
private String cancelReason;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "trip_instance_id", nullable = false)
private TripInstance tripInstance;


    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.bookingTime = now;
        this.bookingDate = now.toLocalDate();
    }

    public void markAsCancelled() {
        LocalDateTime now = LocalDateTime.now();
        this.status = "CANCELLED";
        this.cancelTime = now;
        this.cancelDate = now.toLocalDate();
    }

    public TripInstance getTripInstance() {
    return tripInstance;
}

public void setTripInstance(TripInstance tripInstance) {
    this.tripInstance = tripInstance;
}

}