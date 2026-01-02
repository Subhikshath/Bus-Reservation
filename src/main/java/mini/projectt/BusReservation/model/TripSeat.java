package mini.projectt.BusReservation.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
@Entity
@Table(name = "seats")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Column(name = "status", nullable = false)
    private String status = "AVAILABLE"; // AVAILABLE, HELD, BOOKED

    @Column(name = "passenger_gender")
    private String passengerGender; // "M", "F", "N"

    @Column(name = "seat_position", nullable = false)
    private String seatPosition; // WINDOW, MIDDLE, AISLE

    @Column(name = "seat_type", nullable = false)
    private String seatType; // SEATER, SLEEPER, SEMI_SLEEPER

    @Column(name = "seat_level")
    private String seatLevel; // LOWER, UPPER

    @Column(name = "booked", nullable = false)
    private boolean booked = false;

    @Column(name = "hold_user_id")
    private Long holdUserId;

    @Column(name = "hold_expiry")
    private LocalDateTime holdExpiry;

    @Column(name = "gender_hold")
    private String genderHold;

    @Column(name = "protected_by_booking_id")
    private Long protectedByBookingId;

    @Column(name = "travel_date")
    private LocalDate travelDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    @JsonBackReference
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_id", nullable = false)
    @JsonIgnoreProperties({"trips", "seats"})
    private Bus bus;

    @Column(name = "last_booked_user_id")
    private Long lastBookedUserId;

    @Column(name = "booking_date")
    private LocalDate bookingDate;

    @Column(name = "booking_time")
    private LocalDateTime bookingTime;

    @Column(name = "cancel_date")
    private LocalDate cancelDate;

    @Column(name = "cancel_time")
    private LocalDateTime cancelTime;

    @Column(name = "seat_batch")
    private String seatBatch;

    /* ---------- Booking / Availability Methods ---------- */

    public void markAsBooked(String gender, Long userId, LocalDate travelDate, Long bookingUserId) {
        this.booked = true;
        this.status = "BOOKED";
        this.passengerGender = gender;
        this.holdUserId = null;
        this.holdExpiry = null;
        this.genderHold = null;
        this.protectedByBookingId = null;
        this.travelDate = travelDate;
        this.lastBookedUserId = bookingUserId;
        this.bookingDate = LocalDate.now();
        this.bookingTime = LocalDateTime.now();
        this.cancelDate = null;
        this.cancelTime = null;
    }

    public void markAsCancelled() {
        this.booked = false;
        this.status = "AVAILABLE";
        this.cancelDate = LocalDate.now();
        this.cancelTime = LocalDateTime.now();
    }

    public void markAsAvailable() {
        this.booked = false;
        this.status = "AVAILABLE";
        this.passengerGender = null;
        this.holdUserId = null;
        this.holdExpiry = null;
        this.genderHold = null;
        this.protectedByBookingId = null;
        this.lastBookedUserId = null;
        this.travelDate = null;
        this.bookingDate = null;
        this.bookingTime = null;
        this.cancelDate = null;
        this.cancelTime = null;
    }

    public void markAsHeld(Long userId, int minutes) {
        this.status = "HELD";
        this.holdUserId = userId;
        this.holdExpiry = LocalDateTime.now().plusMinutes(minutes);
        this.genderHold = null;
        this.protectedByBookingId = null;
        this.booked = false;
    }

    public void markAsGenderHeld(String gender, Long protectedByBookingId, int minutes) {
        this.status = "HELD";
        this.booked = false;
        this.holdExpiry = LocalDateTime.now().plusMinutes(minutes);
        this.genderHold = gender;
        this.protectedByBookingId = protectedByBookingId;
        this.holdUserId = null;
    }

    public boolean isAvailable() {
        if ("AVAILABLE".equalsIgnoreCase(status) && !booked) return true;
        if ("HELD".equalsIgnoreCase(status) && holdExpiry != null && LocalDateTime.now().isAfter(holdExpiry)) {
            markAsAvailable();
            return true;
        }
        return false;
    }

    public boolean isHeldByUser(Long userId) {
        return "HELD".equalsIgnoreCase(status) && holdUserId != null && holdUserId.equals(userId);
    }

    public boolean isHeldForGender(String gender, Long userId) {
        if (genderHold != null && holdExpiry != null && holdExpiry.isAfter(LocalDateTime.now())) {
            return !genderHold.equalsIgnoreCase(gender) && !(userId != null && userId.equals(protectedByBookingId));
        }
        return false;
    }

    /* ---------- Helper Methods ---------- */

    @Transient
    public int getRow() {
        try {
            String numPart = seatNumber.replaceAll("[^0-9]", "");
            return Integer.parseInt(numPart);
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }

    @Transient
    public String getSeatNumber() {
        return this.seatNumber;
    }

    public String getGenderHeld() {
        return this.genderHold;
    }


}
