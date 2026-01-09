package mini.projectt.BusReservation.model.trip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import mini.projectt.BusReservation.enums.GenderRestriction;
import mini.projectt.BusReservation.enums.SeatStatus;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusSeat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "trip_seats",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"trip_instance_id", "seat_number"})
       })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class TripSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ================= RELATIONS ================= */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "trip_instance_id", nullable = false)
private TripInstance tripInstance;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_seat_id", nullable = false)
    private BusSeat busSeat;

    /* ================= SNAPSHOT ================= */

    @Column(nullable = false)
    private String seatNumber;

    @Column(nullable = false)
    private String seatPosition;

    @Column(nullable = false)
    private String seatType;

    private String seatLevel;
    private String seatBatch;

    @Column(name = "seat_row")
    private String seatRow;

    /* ================= STATUS ================= */

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status = SeatStatus.AVAILABLE;

    private String passengerGender;
    private LocalDate travelDate;

    /* ================= HOLD ================= */

    private Long holdUserId;
    private LocalDateTime holdExpiry;
    private String genderHold;
    private Long protectedByBookingId;

    /* ================= BOOKING ================= */

    private Long lastBookedUserId;
    private LocalDate bookingDate;
    private LocalDateTime bookingTime;
    private LocalDate cancelDate;
    private LocalDateTime cancelTime;



     @Enumerated(EnumType.STRING)
    private GenderRestriction genderRestriction = GenderRestriction.NONE;

    // ⏱️ NEW (auto unlock time)
    private LocalDateTime restrictionUnlockAt;

    /* ================= LIFECYCLE CALLBACKS ================= */

    @PrePersist
    protected void prePersist() {
        // Ensure status is always set before persisting
        if (this.status == null) {
            this.status = SeatStatus.AVAILABLE;
        }
    }




    /* ================= BUSINESS METHODS ================= */

    public void markAsBooked(String gender, Long userId, LocalDate date) {
        this.status = SeatStatus.BOOKED;

        // NEVER allow null
        this.passengerGender = (gender != null && !gender.isBlank())
                ? gender
                : (this.passengerGender != null ? this.passengerGender : "N");

        this.lastBookedUserId = userId;
        this.travelDate = date;
        this.bookingDate = LocalDate.now();
        this.bookingTime = LocalDateTime.now();

        clearHold();
    }


    public void markAsAvailable() {
        this.status = SeatStatus.AVAILABLE;
        this.passengerGender = null;
        this.lastBookedUserId = null;
        this.travelDate = null;
        this.bookingDate = null;
        this.bookingTime = null;
        this.cancelDate = null;
        this.cancelTime = null;
        clearHold();
    }

    public void markAsHeld(Long userId, int minutes) {
        this.status = SeatStatus.HELD;
        this.holdUserId = userId;
        this.holdExpiry = LocalDateTime.now().plusMinutes(minutes);

        // IMPORTANT: set default passengerGender
        if (this.passengerGender == null) {
            this.passengerGender = "N"; // N = Not specified
        }

        this.genderHold = null;
        this.protectedByBookingId = null;
    }


    public void markAsGenderHeld(String gender, Long userId, int minutes) {
        this.status = SeatStatus.HELD;
        this.genderHold = gender;
        this.holdUserId = userId;
        this.holdExpiry = LocalDateTime.now().plusMinutes(minutes);
        this.protectedByBookingId = userId;
    }

    private void clearHold() {
        this.holdUserId = null;
        this.holdExpiry = null;
        this.genderHold = null;
        this.protectedByBookingId = null;
    }

    /* ================= GETTERS ================= */

    public Long getId() { return id; }
    public Bus getBus() { return bus; }
    public Trip getTrip() { return trip; }
    public BusSeat getBusSeat() { return busSeat; }

    public String getSeatNumber() { return seatNumber; }
    public String getSeatPosition() { return seatPosition; }
    public String getSeatType() { return seatType; }
    public String getSeatLevel() { return seatLevel; }
    public String getSeatBatch() { return seatBatch; }
    public String getSeatRow() { return seatRow; }

    public SeatStatus getStatus() { return status; }
    public String getPassengerGender() { return passengerGender; }
    public LocalDate getTravelDate() { return travelDate; }
    public Long getHoldUserId() { return holdUserId; }
    public LocalDateTime getHoldExpiry() { return holdExpiry; }
    public String getGenderHold() { return genderHold; }
    public Long getProtectedByBookingId() { return protectedByBookingId; }
    public Long getLastBookedUserId() { return lastBookedUserId; }
    public LocalDate getBookingDate() { return bookingDate; }
    public LocalDateTime getBookingTime() { return bookingTime; }
    public LocalDate getCancelDate() { return cancelDate; }
    public LocalDateTime getCancelTime() { return cancelTime; }

    /* ================= SETTERS ================= */

    public void setBus(Bus bus) { this.bus = bus; }
    public void setTrip(Trip trip) { this.trip = trip; }
    public void setBusSeat(BusSeat busSeat) { this.busSeat = busSeat; }

    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public void setSeatPosition(String seatPosition) { this.seatPosition = seatPosition; }
    public void setSeatType(String seatType) { this.seatType = seatType; }
    public void setSeatLevel(String seatLevel) { this.seatLevel = seatLevel; }
    public void setSeatBatch(String seatBatch) { this.seatBatch = seatBatch; }
    public void setSeatRow(String seatRow) { this.seatRow = seatRow; }

    public void setStatus(SeatStatus status) { this.status = status; }
    public void setPassengerGender(String passengerGender) { this.passengerGender = passengerGender; }
    public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }
    public void setHoldUserId(Long holdUserId) { this.holdUserId = holdUserId; }
    public void setHoldExpiry(LocalDateTime holdExpiry) { this.holdExpiry = holdExpiry; }
    public void setGenderHold(String genderHold) { this.genderHold = genderHold; }
    public void setProtectedByBookingId(Long protectedByBookingId) { this.protectedByBookingId = protectedByBookingId; }
    public void setLastBookedUserId(Long lastBookedUserId) { this.lastBookedUserId = lastBookedUserId; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    public void setBookingTime(LocalDateTime bookingTime) { this.bookingTime = bookingTime; }
    public void setCancelDate(LocalDate cancelDate) { this.cancelDate = cancelDate; }
    public void setCancelTime(LocalDateTime cancelTime) { this.cancelTime = cancelTime; }


    public GenderRestriction getGenderRestriction() {
    return genderRestriction;
}

public void setGenderRestriction(GenderRestriction genderRestriction) {
    this.genderRestriction = genderRestriction;
}

public LocalDateTime getRestrictionUnlockAt() {
    return restrictionUnlockAt;
}

public void setRestrictionUnlockAt(LocalDateTime restrictionUnlockAt) {
    this.restrictionUnlockAt = restrictionUnlockAt;
}


/* ================= TRIP INSTANCE ================= */

public TripInstance getTripInstance() {
    return tripInstance;
}

public void setTripInstance(TripInstance tripInstance) {
    this.tripInstance = tripInstance;

    /* ================= TRIP INSTANCE ================= */



}


}
