package mini.projectt.BusReservation.service.ownerService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import mini.projectt.BusReservation.dto.FieldChangeDTO;
import mini.projectt.BusReservation.dto.TripSnapshotDTO;
import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.dto.adminDTO.TripRequestAdminDTO;
import mini.projectt.BusReservation.enums.TripRequestType;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.model.owner.Owner;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.trip.TripRequest;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.BusRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.repository.ownerRepository.OwnerRepository;
import mini.projectt.BusReservation.repository.ownerRepository.TripRequestRepository;
import mini.projectt.BusReservation.util.TripDiffUtil;





@Service
public class TripRequestService {

    private final TripRequestRepository repo;
    private final TripRepository tripRepository;
    private final TripService tripService;
    private final BusRepository busRepository;
    private final OwnerRepository ownerRepository;
    private final BookingRepository bookingRepository;
    private final ObjectMapper mapper;

    public TripRequestService(
            TripRequestRepository repo,
            TripRepository tripRepository,
            TripService tripService,
            BusRepository busRepository,
            OwnerRepository ownerRepository,
            BookingRepository bookingRepository,
            ObjectMapper mapper) {

        this.repo = repo;
        this.tripRepository = tripRepository;
        this.tripService = tripService;
        this.busRepository = busRepository;
        this.ownerRepository = ownerRepository;
        this.bookingRepository = bookingRepository;
        this.mapper = mapper;
    }




    /* ============================================================
     * OWNER → CREATE REQUESTS
     * ============================================================ */

    // ---------- ADD ----------
    @Transactional
    public void createAddRequest(String email, Long busId, TripDTO dto) {

        validateAddTripPayload(dto);

        Owner owner = ownerRepository.findByUser_Email(email)
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        TripRequest req = new TripRequest();
        req.setOwner(owner);
        req.setBus(bus);
        req.setRequestType(TripRequestType.ADD);
        req.setStatus(RequestStatus.PENDING);
        req.setPayload(toJson(dto));

        repo.save(req);
    }

    // ---------- UPDATE / PATCH / DELETE ----------
    @Transactional
    public void createTripRequest(
            String email,
            Long tripId,
            TripRequestType type,
            Object payload) {

        Owner owner = ownerRepository.findByUser_Email(email)
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        TripRequest req = new TripRequest();
        req.setOwner(owner);
        req.setTrip(trip);
        req.setBus(trip.getBus());
        req.setRequestType(type);
        req.setStatus(RequestStatus.PENDING);
        req.setPayload(toJson(payload));

        repo.save(req);
    }

    /* ============================================================
     * ADMIN → APPROVE
     * ============================================================ */


    @Transactional
    public void approve(Long requestId) {

        TripRequest req = repo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Request already processed");
        }

        switch (req.getRequestType()) {

            case ADD -> {
                TripDTO dto = fromJson(req.getPayload(), TripDTO.class);
                validateAddTripPayload(dto);
                Trip trip = tripService.addTripFromRequest(dto, req.getBus());
                req.setTrip(trip);

            }

            case UPDATE -> {
                validateTripReference(req);
                TripDTO dto = fromJson(req.getPayload(), TripDTO.class);
                tripService.updateTrip(req.getTrip().getId(), dto);
            }

            case PATCH -> {
                validateTripReference(req);
                Map<String, Object> patch =
                        fromJson(req.getPayload(), Map.class);
                tripService.patchTrip(req.getTrip().getId(), patch);
            }
case DELETE -> {
    validateTripReference(req);

    Trip trip = req.getTrip();
    Long tripId = trip.getId();

    long bookingCount = bookingRepository.countByTrip_Id(tripId);
    if (bookingCount > 0) {
        throw new RuntimeException(
            "Cannot delete trip. Bookings exist: " + bookingCount
        );
    }

    // 🔥 BREAK FK FIRST
    req.setTrip(null);
    repo.save(req);   // flush FK removal

    // 🔥 NOW SAFE TO DELETE
    tripService.deleteTrip(tripId);
}


        }

        req.setStatus(RequestStatus.APPROVED);
        repo.save(req);
    }

    /* ============================================================
     * ADMIN → DENY
     * ============================================================ */

    @Transactional
    public void deny(Long requestId, String reason) {

        TripRequest req = repo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Request already processed");
        }

        req.setStatus(RequestStatus.REJECTED);
        req.setAdminMessage(
                reason != null ? reason : "Denied by admin"
        );
        repo.save(req);
    }

    /* ============================================================
 * ADMIN → READ OPERATIONS (DTO SAFE)
 * ============================================================ */

@Transactional(readOnly = true)
public List<TripRequestAdminDTO> getAllTripRequestsForAdmin() {
    return repo.findAll()
            .stream()
            .map(this::toAdminDTO)
            .toList();
}



@Transactional(readOnly = true)
public List<TripRequestAdminDTO> getPendingForAdmin() {
    return repo.findByStatus(RequestStatus.PENDING).stream()
            .map(this::toAdminDTO)
            .toList();
}

@Transactional(readOnly = true)
public List<TripRequestAdminDTO> getByBusForAdmin(Long busId) {
    return repo.findByBus_Id(busId).stream()
            .map(this::toAdminDTO)
            .toList();
}

@Transactional(readOnly = true)
public List<TripRequestAdminDTO> getByOwnerForAdmin(Long ownerId) {
    return repo.findByOwner_Id(ownerId).stream()
            .map(this::toAdminDTO)
            .toList();
}


    /* ============================================================
     * ADMIN DTO MAPPER
     * ============================================================ */

   private TripRequestAdminDTO toAdminDTO(TripRequest req) {

    TripRequestAdminDTO dto = new TripRequestAdminDTO();

    // ===== REQUEST INFO =====
    dto.setRequestId(req.getId());
    dto.setRequestType(req.getRequestType());
    dto.setStatus(req.getStatus());
    dto.setCreatedAt(req.getCreatedAt());
    dto.setUpdatedAt(req.getUpdatedAt());
    dto.setAdminMessage(req.getAdminMessage());

    // ===== OWNER INFO =====
    dto.setOwnerId(req.getOwner().getId());
    dto.setOwnerEmail(req.getOwner().getUser().getEmail());
    dto.setOwnerName(req.getOwner().getUser().getName());

    // ===== BUS INFO =====
    dto.setBusId(req.getBus().getId());
    dto.setBusNo(req.getBus().getBusNo());
    dto.setBusName(req.getBus().getBusName());

    // ===== TRIP INFO =====
    dto.setTripId(
        req.getTrip() != null ? req.getTrip().getId() : null
    );

    // ===== CHANGES =====
    dto.setChanges(buildChanges(req));

    return dto;
}


    /* ============================================================
     * OLD vs NEW CHANGES (⭐ IMPORTANT)
     * ============================================================ */

private TripSnapshotDTO toSnapshot(Trip trip) {
        if (trip == null) return null;

        return new TripSnapshotDTO(
            trip.getId(),
            trip.getBus().getBusNo(),
            trip.getBus().getBusName(),
            trip.getSource(),
            trip.getDestination(),
            trip.getTripType().name(),
            trip.getPrice(),
            trip.getStatus().name()
        );
    }


    private Map<String, FieldChangeDTO> buildChanges(TripRequest req) {

        try {
            switch (req.getRequestType()) {

                case ADD -> {
                    TripDTO newTrip =
                            mapper.readValue(req.getPayload(), TripDTO.class);

                    Map<String, FieldChangeDTO> map = new HashMap<>();
                    map.put("NEW_TRIP",
                            new FieldChangeDTO(null, newTrip));
                    return map;
                }

                case UPDATE -> {
                    TripDTO newTrip =
                            mapper.readValue(req.getPayload(), TripDTO.class);
                    return TripDiffUtil.calculateDiff(req.getTrip(), newTrip);
                }

                case PATCH -> {
                    Map<String, Object> patch =
                            mapper.readValue(req.getPayload(), Map.class);

                    Map<String, FieldChangeDTO> diff = new HashMap<>();
                    patch.forEach((k, v) -> {
                        Object oldVal = getFieldValue(req.getTrip(), k);
                        diff.put(k, new FieldChangeDTO(oldVal, v));
                    });
                    return diff;
                }

                case DELETE -> {
    Map<String, FieldChangeDTO> map = new HashMap<>();
    map.put(
        "DELETE_TRIP",
        new FieldChangeDTO(
            toSnapshot(req.getTrip()), // ✅ SAFE DTO
            null
        )
    );
    return map;
}

            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to build changes", e);
        }

        return Map.of();
    }

    /* ============================================================
     * HELPERS
     * ============================================================ */

    private void validateTripReference(TripRequest req) {
        if (req.getTrip() == null) {
            throw new RuntimeException("Trip reference missing");
        }
    }

    private Object getFieldValue(Trip trip, String field) {
        try {
            var f = Trip.class.getDeclaredField(field);
            f.setAccessible(true);
            return f.get(trip);
        } catch (Exception e) {
            return null;
        }
    }

    private String toJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("JSON conversion failed", e);
        }
    }

    private <T> T fromJson(String json, Class<T> cls) {
        try {
            return mapper.readValue(json, cls);
        } catch (Exception e) {
            throw new RuntimeException("Invalid JSON payload", e);
        }
    }

    private void validateAddTripPayload(TripDTO dto) {

        if (dto.getSource() == null || dto.getDestination() == null)
            throw new RuntimeException("Source & destination required");

        if (dto.getTripType() == null)
            throw new RuntimeException("Trip type required");

        if (dto.getDepartureTime() == null || dto.getArrivalTime() == null)
            throw new RuntimeException("Departure & arrival time required");

        if (dto.getPrice() <= 0)
            throw new RuntimeException("Price must be greater than zero");
    }
}
