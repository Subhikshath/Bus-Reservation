package mini.projectt.BusReservation.dto.adminDTO;

import mini.projectt.BusReservation.enums.TripType;
import mini.projectt.BusReservation.enums.TripStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TripDTO {
  @NotBlank(message = "Bus number is required")
    private String busNo;

    @NotBlank(message = "Bus name is required")
    private String busName;

    @NotBlank(message = "Source is required")
    private String source;

    @NotBlank(message = "Destination is required")
    private String destination;

    private LocalDate travelDate; // required only for ONE_TIME

    private LocalDate startDate;
    private LocalDate endDate;

    @NotNull(message = "Departure time is required")
    private LocalTime departureTime;

    @NotNull(message = "Arrival time is required")
    private LocalTime arrivalTime;

    @Min(value = 1, message = "Price must be greater than zero")
    private double price;

    @NotNull(message = "Trip type is required")
    private TripType tripType;
    
    List<String> genderRestrictedSeats;
Integer unlockHoursBeforeDeparture;


    private TripStatus status = TripStatus.ACTIVE;

    // Getters and Setters
    public String getBusNo() { return busNo; }
    public void setBusNo(String busNo) { this.busNo = busNo; }

    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalDate getstartDate() { return startDate; }
    public void setstartDate(LocalDate startDate) { this.startDate = startDate; }

     public LocalDate getendDate() { return endDate; }
    public void setendtDate(LocalDate endDate) { this.endDate = endDate; }



     public LocalDate getTravelDate() { return travelDate; }
    public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }



    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    public LocalTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public TripType getTripType() { return tripType; }
    public void setTripType(TripType tripType) { this.tripType = tripType; }

    public TripStatus getStatus() { return status; }
    public void setStatus(TripStatus status) { this.status = status; }
}
