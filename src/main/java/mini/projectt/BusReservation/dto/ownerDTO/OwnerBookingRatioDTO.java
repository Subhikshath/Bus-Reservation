package mini.projectt.BusReservation.dto.ownerDTO;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OwnerBookingRatioDTO {
    private long confirmed;
    private long cancelled;
    private long hold;
}