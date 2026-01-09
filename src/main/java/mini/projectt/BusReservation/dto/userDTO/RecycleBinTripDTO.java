package mini.projectt.BusReservation.dto.userDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class RecycleBinTripDTO {
    private String bookingCode;
    private LocalDateTime deletedAt;
}
