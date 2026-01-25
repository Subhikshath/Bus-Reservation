package mini.projectt.BusReservation.dto.ownerDTO;

import mini.projectt.BusReservation.model.enums.RequestStatus;
import java.util.List;
import java.time.LocalDateTime;

public record BusRequestResponseDTO(
        Long requestId,

        // Bus
        String busNo,
        String busName,
        String busType,
        String seatType,
        String layout,
        int totalSeats,

        // Owner
        Long ownerId,
        String ownerName,
        String ownerEmail,

        // Status
        RequestStatus status,
        String adminMessage,
        LocalDateTime requestedAt,

         // Media
        List<BusImageDTO> images,
        List<BusDocumentDTO> documents
) {}
