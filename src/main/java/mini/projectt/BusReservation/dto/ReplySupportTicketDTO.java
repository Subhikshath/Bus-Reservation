package mini.projectt.BusReservation.dto;

import lombok.Data;

@Data
public class ReplySupportTicketDTO {
    private Long parentTicketId;
    private String content;
}
