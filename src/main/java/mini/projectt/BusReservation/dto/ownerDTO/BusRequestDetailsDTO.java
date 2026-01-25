package mini.projectt.BusReservation.dto.ownerDTO;

import java.util.List;

public record BusRequestDetailsDTO(
        Long requestId,

        // Bus details
        String busNo,
        String busName,
        String busType,
        String seatType,
        String layout,
        int totalSeats,

        // Owner details
        Long ownerId,
        String ownerName,
        String ownerEmail,

        // Images
        List<BusImageDTO> images,

        // Documents
        List<BusDocumentDTO> documents
) {}
