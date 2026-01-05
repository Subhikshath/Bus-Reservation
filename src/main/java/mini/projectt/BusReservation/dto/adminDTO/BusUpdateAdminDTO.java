package mini.projectt.BusReservation.dto.adminDTO;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.BusFieldChangeDTO;
import mini.projectt.BusReservation.model.enums.RequestStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusUpdateAdminDTO {

    private Long requestId;
    private Long busId;
    private String busName;

    private String ownerName;
    private String ownerEmail;

    private RequestStatus status;
    private LocalDateTime requestedAt;

    // 🔥 OLD vs NEW CHANGES
    private List<BusFieldChangeDTO> changes;
}
