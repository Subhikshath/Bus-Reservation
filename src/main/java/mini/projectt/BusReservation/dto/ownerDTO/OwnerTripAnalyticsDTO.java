package mini.projectt.BusReservation.dto.ownerDTO;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerTripAnalyticsDTO {
    private long confirmedBookings;
    private long cancelledBookings;
    private double revenue;
    private double occupancyPercentage;
    private int performanceScore;
}
