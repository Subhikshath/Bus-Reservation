package mini.projectt.BusReservation.dto.adminDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for TripSeat response to avoid lazy loading issues
 */
public class TripSeatResponseDTO {

    private Long seatId;
    private String seatNumber;
    private String seatType;
    private String seatPosition;
    private String seatRow;
    private String seatLevel;
    private String seatBatch;
    private String status;
    private String passengerGender;
    private Long tripId;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private Long busId;
    private String busName;
    private String busType;
    private LocalDateTime holdExpiry;

    // Constructors
    public TripSeatResponseDTO() {
    }

    public TripSeatResponseDTO(Long seatId, String seatNumber, String seatType, String seatPosition,
                              String seatRow, String seatLevel, String seatBatch, String status,
                              String passengerGender, Long tripId, String source, String destination,
                              LocalDate travelDate, Long busId, String busName, String busType,
                              LocalDateTime holdExpiry) {
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.seatPosition = seatPosition;
        this.seatRow = seatRow;
        this.seatLevel = seatLevel;
        this.seatBatch = seatBatch;
        this.status = status;
        this.passengerGender = passengerGender;
        this.tripId = tripId;
        this.source = source;
        this.destination = destination;
        this.travelDate = travelDate;
        this.busId = busId;
        this.busName = busName;
        this.busType = busType;
        this.holdExpiry = holdExpiry;
    }

    // Getters and Setters
    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }

    public String getSeatPosition() {
        return seatPosition;
    }

    public void setSeatPosition(String seatPosition) {
        this.seatPosition = seatPosition;
    }

    public String getSeatRow() {
        return seatRow;
    }

    public void setSeatRow(String seatRow) {
        this.seatRow = seatRow;
    }

    public String getSeatLevel() {
        return seatLevel;
    }

    public void setSeatLevel(String seatLevel) {
        this.seatLevel = seatLevel;
    }

    public String getSeatBatch() {
        return seatBatch;
    }

    public void setSeatBatch(String seatBatch) {
        this.seatBatch = seatBatch;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPassengerGender() {
        return passengerGender;
    }

    public void setPassengerGender(String passengerGender) {
        this.passengerGender = passengerGender;
    }

    public Long getTripId() {
        return tripId;
    }

    public void setTripId(Long tripId) {
        this.tripId = tripId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public Long getBusId() {
        return busId;
    }

    public void setBusId(Long busId) {
        this.busId = busId;
    }

    public String getBusName() {
        return busName;
    }

    public void setBusName(String busName) {
        this.busName = busName;
    }

    public String getBusType() {
        return busType;
    }

    public void setBusType(String busType) {
        this.busType = busType;
    }

    public LocalDateTime getHoldExpiry() {
        return holdExpiry;
    }

    public void setHoldExpiry(LocalDateTime holdExpiry) {
        this.holdExpiry = holdExpiry;
    }
}





