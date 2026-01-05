package mini.projectt.BusReservation.dto.ownerDTO;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class OwnerComplianceDTO {
    private LocalDate rcExpiry;
    private LocalDate insuranceExpiry;
    private LocalDate permitExpiry;
}
