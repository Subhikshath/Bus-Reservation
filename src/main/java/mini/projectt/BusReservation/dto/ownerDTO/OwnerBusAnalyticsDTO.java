package mini.projectt.BusReservation.dto.ownerDTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import mini.projectt.BusReservation.dto.adminDTO.TripSummaryDTO;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.trip.Trip;

import java.util.List;

@Data
@AllArgsConstructor
public class OwnerBusAnalyticsDTO {
    private BusSummaryDTO bus;
    private List<TripSummaryDTO> trips;

    private long totalBookings;
    private double totalRevenue;
}
