package mini.projectt.BusReservation.dto.ownerDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BusUpdateRequestDTO {

    private String busName;
    private String busType;
    private String seatType;
    private String layout;
    private Integer totalSeats;

    private Boolean wifi;
    private Boolean chargingPoint;
    private Boolean blanket;
    private Boolean waterBottle;
    private Boolean cctv;
    private Boolean gps;
    private Boolean emergencyExit;
}
