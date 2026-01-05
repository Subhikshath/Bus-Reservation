package mini.projectt.BusReservation.dto.ownerDTO;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class OwnerPeakDayDTO {
    private LocalDate date;
    private long bookingCount;
}
