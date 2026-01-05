package mini.projectt.BusReservation.dto.adminDTO;

import lombok.Data;

import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class TripSummaryDTO {
    private Long id;
    private String source;
    private String destination;
    private String departureTime;
    private String arrivalTime;
}
