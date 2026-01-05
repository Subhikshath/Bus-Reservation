package mini.projectt.BusReservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TripSnapshotDTO {

    private Long id;
    private String busNo;
    private String busName;
    private String source;
    private String destination;
    private String tripType;
    private Double price;
    private String status;
}
