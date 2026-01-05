package mini.projectt.BusReservation.dto.adminDTO;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import mini.projectt.BusReservation.dto.FieldChangeDTO;
import mini.projectt.BusReservation.enums.TripRequestType;
import mini.projectt.BusReservation.model.enums.RequestStatus;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TripRequestAdminDTO {

    // ===== REQUEST INFO =====
    private Long requestId;
    private TripRequestType requestType;
    private RequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String adminMessage;

    // ===== OWNER INFO =====
    private Long ownerId;
    private String ownerEmail;
    private String ownerName;

    // ===== BUS INFO =====
    private Long busId;
    private String busNo;
    private String busName;

    // ===== TRIP INFO =====
    private Long tripId;

    // ===== OLD vs NEW CHANGES =====
    private Map<String, FieldChangeDTO> changes;

    /* ================= GETTERS & SETTERS ================= */

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public TripRequestType getRequestType() { return requestType; }
    public void setRequestType(TripRequestType requestType) { this.requestType = requestType; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getAdminMessage() { return adminMessage; }
    public void setAdminMessage(String adminMessage) { this.adminMessage = adminMessage; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public Long getBusId() { return busId; }
    public void setBusId(Long busId) { this.busId = busId; }

    public String getBusNo() { return busNo; }
    public void setBusNo(String busNo) { this.busNo = busNo; }

    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }

    public Long getTripId() { return tripId; }
    public void setTripId(Long tripId) { this.tripId = tripId; }

    public Map<String, FieldChangeDTO> getChanges() { return changes; }
    public void setChanges(Map<String, FieldChangeDTO> changes) { this.changes = changes; }
}
