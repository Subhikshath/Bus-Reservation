package mini.projectt.BusReservation.dto;

import lombok.Data;

@Data
public class SendSupportTicketDTO {
    private Long receiverId;
    private String receiverRole; // USER / OWNER / ADMIN
    private String subject;
    private String content;
}

