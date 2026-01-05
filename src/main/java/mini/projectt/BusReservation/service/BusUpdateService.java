package mini.projectt.BusReservation.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import mini.projectt.BusReservation.dto.adminDTO.BusUpdateAdminDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusFieldChangeDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusUpdateRequestDTO;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusFeature;
import mini.projectt.BusReservation.model.bus.BusUpdateRequest;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.repository.BusRepository;
import mini.projectt.BusReservation.repository.ownerRepository.BusUpdateRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BusUpdateService {

    private final BusUpdateRequestRepository repo;
    private final BusRepository busRepository;
    private final ObjectMapper objectMapper;

    public BusUpdateService(
            BusUpdateRequestRepository repo,
            BusRepository busRepository,
            ObjectMapper objectMapper) {
        this.repo = repo;
        this.busRepository = busRepository;
        this.objectMapper = objectMapper;
    }

    /* ================= OWNER → CREATE UPDATE REQUEST ================= */

 @Transactional
public void createUpdateRequest(Long busId, String ownerEmail, BusUpdateRequestDTO dto) {

    Bus bus = busRepository.findById(busId)
            .orElseThrow(() -> new RuntimeException("Bus not found"));

    if (bus.getOwner() == null || bus.getOwner().getUser() == null) {
        throw new RuntimeException("Bus owner mapping missing");
    }

    String actualOwnerEmail = bus.getOwner().getUser().getEmail();

    if (!actualOwnerEmail.equalsIgnoreCase(ownerEmail.trim())) {
        throw new RuntimeException("Unauthorized bus access");
    }

    /* 🔥 AUTO REJECT OLD PENDING REQUEST */
    repo.findByBusAndStatus(bus, RequestStatus.PENDING)
        .ifPresent(old -> {
            old.setStatus(RequestStatus.REJECTED);
            old.setAdminMessage("Auto-rejected due to new update request");
            repo.save(old);
        });

    BusUpdateRequest req = new BusUpdateRequest();
    req.setBus(bus);
    req.setOwner(bus.getOwner());
    req.setUpdatePayload(toJson(dto));
    req.setStatus(RequestStatus.PENDING);

    repo.save(req);
}


    /* ================= ADMIN → VIEW ALL REQUESTS ================= */

    @Transactional(readOnly = true)
    public List<BusUpdateAdminDTO> getAllRequestsForAdmin() {

        return repo.findAll().stream().map(req -> {

            Bus bus = req.getBus();
            Map<String, Object> updates = parseJson(req.getUpdatePayload());
            List<BusFieldChangeDTO> changes = buildDiff(bus, updates);

            return new BusUpdateAdminDTO(
                    req.getId(),
                    bus.getId(),
                    bus.getBusName(),
                    req.getOwner().getUser().getName(),
                    req.getOwner().getUser().getEmail(),
                    req.getStatus(),
                    req.getCreatedAt(),     // ✅ auditing field
                    changes
            );
        }).toList();
    }

    /* ================= ADMIN → VIEW PENDING ================= */

    public List<BusUpdateRequest> getPendingRequests() {
        return repo.findByStatus(RequestStatus.PENDING);
    }

    /* ================= ADMIN → APPROVE ================= */

    @Transactional
    public void approveBusUpdate(Long requestId) {

        BusUpdateRequest req = repo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Request already processed: " + req.getStatus());
        }

        Bus bus = req.getBus();

        try {
            BusUpdateRequestDTO dto =
                    objectMapper.readValue(req.getUpdatePayload(), BusUpdateRequestDTO.class);

            // -------- APPLY BUS FIELDS --------
            if (dto.getBusName() != null) bus.setBusName(dto.getBusName());
            if (dto.getBusType() != null) bus.setBusType(dto.getBusType());
            if (dto.getSeatType() != null) bus.setSeatType(dto.getSeatType());
            if (dto.getLayout() != null) bus.setLayout(dto.getLayout());
            if (dto.getTotalSeats() != null) bus.setTotalSeats(dto.getTotalSeats());

            // -------- APPLY FEATURES --------
            BusFeature feature = bus.getBusFeature();
            if (feature == null) {
                feature = new BusFeature();
                feature.setBus(bus);
                bus.setBusFeature(feature);
            }

            if (dto.getWifi() != null) feature.setWifi(dto.getWifi());
            if (dto.getChargingPoint() != null) feature.setChargingPoint(dto.getChargingPoint());
            if (dto.getBlanket() != null) feature.setBlanket(dto.getBlanket());
            if (dto.getWaterBottle() != null) feature.setWaterBottle(dto.getWaterBottle());
            if (dto.getCctv() != null) feature.setCctv(dto.getCctv());
            if (dto.getGps() != null) feature.setGps(dto.getGps());
            if (dto.getEmergencyExit() != null) feature.setEmergencyExit(dto.getEmergencyExit());

            busRepository.save(bus);

            req.setStatus(RequestStatus.APPROVED);
            repo.save(req);   // ✅ updatedAt auto-filled by auditing

        } catch (Exception e) {
            throw new RuntimeException("Failed to apply bus update", e);
        }
    }

    /* ================= ADMIN → DENY ================= */

    @Transactional
    public void denyBusUpdate(Long requestId, String reason) {

        BusUpdateRequest req = repo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Cannot deny request with status: " + req.getStatus());
        }

        req.setStatus(RequestStatus.REJECTED);
        req.setAdminMessage(
                (reason == null || reason.isBlank())
                        ? "Denied by admin"
                        : reason
        );

        repo.save(req);   // ✅ updatedAt auto-filled
    }

    /* ================= HELPER METHODS ================= */

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("JSON serialization failed", e);
        }
    }

    private Map<String, Object> parseJson(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("JSON parsing failed", e);
        }
    }

    private List<BusFieldChangeDTO> buildDiff(Bus bus, Map<String, Object> updates) {

        List<BusFieldChangeDTO> changes = new ArrayList<>();
        BusFeature feature = bus.getBusFeature();

        updates.forEach((key, newValue) -> {

            Object oldValue = switch (key) {
                case "busName" -> bus.getBusName();
                case "busType" -> bus.getBusType();
                case "seatType" -> bus.getSeatType();
                case "layout" -> bus.getLayout();
                case "totalSeats" -> bus.getTotalSeats();

                case "wifi" -> feature != null && feature.isWifi();
                case "chargingPoint" -> feature != null && feature.isChargingPoint();
                case "blanket" -> feature != null && feature.isBlanket();
                case "waterBottle" -> feature != null && feature.isWaterBottle();
                case "cctv" -> feature != null && feature.isCctv();
                case "gps" -> feature != null && feature.isGps();
                case "emergencyExit" -> feature != null && feature.isEmergencyExit();
                default -> null;
            };

            if (oldValue != null && !Objects.equals(oldValue.toString(), newValue.toString())) {
                changes.add(new BusFieldChangeDTO(key, oldValue, newValue));
            }
        });

        return changes;
    }
}
