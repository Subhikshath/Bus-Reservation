package mini.projectt.BusReservation.dto.ownerDTO;

import mini.projectt.BusReservation.model.enums.RequestStatus;

import java.time.LocalDateTime;

public record BusRequestResponseDTO(
        Long id,
        String busNo,
        String busName,
        String busType,
        String seatType,
        String layout,
        int totalSeats,
        String ownerEmail,
        RequestStatus status,
        String adminMessage,
        LocalDateTime requestedAt
) {}
