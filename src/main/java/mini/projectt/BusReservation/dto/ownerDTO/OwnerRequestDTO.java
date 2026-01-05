package mini.projectt.BusReservation.dto.ownerDTO;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.model.enums.RequestStatus;

@Data
@NoArgsConstructor
public class OwnerRequestDTO {

    private Long requestId;
    private String requestType;
    private RequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime actionedAt;

    // 🔴 THIS CONSTRUCTOR IS WHAT JPQL NEEDS
    public OwnerRequestDTO(
            Long requestId,
            String requestType,
            RequestStatus status,
            LocalDateTime createdAt,
            LocalDateTime actionedAt
    ) {
        this.requestId = requestId;
        this.requestType = requestType;
        this.status = status;
        this.createdAt = createdAt;
        this.actionedAt = actionedAt;
    }
}
