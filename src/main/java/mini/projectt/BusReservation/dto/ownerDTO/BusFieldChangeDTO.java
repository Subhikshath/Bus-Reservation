package mini.projectt.BusReservation.dto.ownerDTO;

public record BusFieldChangeDTO(
        String field,
        Object oldValue,
        Object newValue
) {}