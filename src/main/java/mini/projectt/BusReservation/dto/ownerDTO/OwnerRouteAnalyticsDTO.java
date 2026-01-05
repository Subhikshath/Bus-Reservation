package mini.projectt.BusReservation.dto.ownerDTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Used for:
 * - Route popularity analytics
 * - Repeat route booking analysis
 * - Owner/Admin dashboard charts
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OwnerRouteAnalyticsDTO {

    private String route;        // e.g. "Chennai → Coimbatore"
    private long bookingCount;   // total bookings for this route
}