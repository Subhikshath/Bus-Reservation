package mini.projectt.BusReservation.service.ownerService;

// import jakarta.transaction.Transactional;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.dto.ownerDTO.BusFullResponseDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusRequestDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusRequestResponseDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusUpdateRequestDTO;
import mini.projectt.BusReservation.enums.TripType;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusCompliance;
import mini.projectt.BusReservation.model.bus.BusFeature;
import mini.projectt.BusReservation.model.bus.BusRequest;
import mini.projectt.BusReservation.model.bus.BusSeat;
import mini.projectt.BusReservation.model.bus.BusUpdateRequest;
import mini.projectt.BusReservation.model.owner.Owner;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.*;
import mini.projectt.BusReservation.repository.ownerRepository.BusComplianceRepository;
import mini.projectt.BusReservation.repository.ownerRepository.BusFeatureRepository;
import mini.projectt.BusReservation.repository.ownerRepository.BusRequestRepository;
import mini.projectt.BusReservation.repository.ownerRepository.OwnerRepository;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BusService {
    @Autowired
private BusFeatureRepository busFeatureRepo;

@Autowired
private BusComplianceRepository busComplianceRepo;


    @Autowired
    private BusRepository busRepository;

    @Autowired
    private BusSeatRepository busSeatRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private BusRequestRepository busRequestRepository;

    /* =========================================================
       OWNER → BUS REQUEST (ADMIN APPROVAL FLOW)
       ========================================================= */


       @Transactional(readOnly = true)
public List<BusRequestResponseDTO> getAllBusRequests() {

    return busRequestRepository.findAll()
            .stream()
            .map(req -> new BusRequestResponseDTO(
                    req.getId(),
                    req.getBusNo(),
                    req.getBusName(),
                    req.getBusType(),
                    req.getSeatType(),
                    req.getLayout(),
                    req.getTotalSeats(),
                    req.getOwner().getUser().getEmail(), // ✅ works now
                    req.getStatus(),
                    req.getAdminMessage(),
                    req.getRequestedAt()
            ))
            .toList();
}





public List<Bus> getOwnerBuses(String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    Owner owner = ownerRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Owner not approved"));

    return busRepository.findByOwner(owner);
}



public BusFullResponseDTO getBusFullDetails(Long busId, String ownerEmail) {

    User user = userRepository.findByEmail(ownerEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));

    Owner owner = ownerRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Owner not approved"));

    Bus bus = busRepository.findById(busId)
            .orElseThrow(() -> new RuntimeException("Bus not found"));

    // 🔒 OWNERSHIP CHECK (CRITICAL)
    if (!bus.getOwner().getId().equals(owner.getId())) {
        throw new RuntimeException("Unauthorized access to this bus");
    }

    BusFeature feature = bus.getBusFeature();
    BusCompliance compliance = bus.getBusCompliance();

    return new BusFullResponseDTO(
            bus.getId(),
            bus.getBusNo(),
            bus.getBusName(),
            bus.getBusType(),
            bus.getSeatType(),
            bus.getLayout(),
            bus.getTotalSeats(),

            // FEATURES
            feature != null && feature.isWifi(),
            feature != null && feature.isChargingPoint(),
            feature != null && feature.isBlanket(),
            feature != null && feature.isWaterBottle(),
            feature != null && feature.isCctv(),
            feature != null && feature.isGps(),
            feature != null && feature.isEmergencyExit(),

            // COMPLIANCE
            compliance != null ? compliance.getRcNumber() : null,
            compliance != null ? compliance.getInsuranceNumber() : null,
            compliance != null ? compliance.getInsuranceExpiry() : null,
            compliance != null ? compliance.getPermitType() : null,
            compliance != null ? compliance.getPermitExpiry() : null,
            compliance != null && compliance.isPollutionCertificate()
    );
}


 @Transactional
    public void submitBusRequest(String email, BusRequestDTO dto) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Owner owner = ownerRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Owner not approved"));

        BusRequest request = new BusRequest();

        // ===== BASIC BUS INFO =====
        request.setBusNo(dto.busNo());
        request.setBusName(dto.busName());
        request.setBusType(dto.busType());
        request.setSeatType(dto.seatType());
        request.setLayout(dto.layout());
        request.setTotalSeats(dto.totalSeats());

        // ===== OWNER & STATUS =====
        request.setOwner(owner);
        request.setStatus(RequestStatus.PENDING);
        request.setRequestedAt(LocalDateTime.now());

        // ===== FEATURES =====
        request.setWifi(dto.wifi());
        request.setChargingPoint(dto.chargingPoint());
        request.setBlanket(dto.blanket());
        request.setWaterBottle(dto.waterBottle());
        request.setCctv(dto.cctv());
        request.setGps(dto.gps());
        request.setEmergencyExit(dto.emergencyExit());

        // ===== COMPLIANCE =====
        request.setRcNumber(dto.rcNumber());
        request.setInsuranceNumber(dto.insuranceNumber());
        request.setPermitType(dto.permitType());
        request.setInsuranceExpiry(dto.insuranceExpiry());
        request.setPermitExpiry(dto.permitExpiry());
        request.setPollutionCertificate(dto.pollutionCertificate());

        busRequestRepository.save(request);
    } 





 @Transactional
public void approveBus(Long requestId) {

    BusRequest req = busRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found"));

    if (req.getStatus() != RequestStatus.PENDING) {
        throw new RuntimeException("Request already processed");
    }

    // 1️⃣ Create Bus
    Bus bus = new Bus();
    bus.setBusNo(req.getBusNo());
    bus.setBusName(req.getBusName());
    bus.setBusType(req.getBusType());
    bus.setSeatType(req.getSeatType());
    bus.setLayout(req.getLayout());
    bus.setTotalSeats(req.getTotalSeats());
    bus.setOwner(req.getOwner());
    bus.setActive(true);

    Bus savedBus = busRepository.save(bus);

    // 2️⃣ SAVE FEATURES (Amenities)
    BusFeature feature = new BusFeature();
    feature.setBus(savedBus);

    feature.setWifi(req.isWifi());
    feature.setChargingPoint(req.isChargingPoint());
    feature.setBlanket(req.isBlanket());
    feature.setWaterBottle(req.isWaterBottle());
    feature.setCctv(req.isCctv());
    feature.setGps(req.isGps());
    feature.setEmergencyExit(req.isEmergencyExit());

    busFeatureRepo.save(feature);

    // 3️⃣ SAVE COMPLIANCE (Documents)
    BusCompliance compliance = new BusCompliance();
    compliance.setBus(savedBus);

    compliance.setRcNumber(req.getRcNumber());
    compliance.setInsuranceNumber(req.getInsuranceNumber());
    compliance.setPermitType(req.getPermitType());
    compliance.setInsuranceExpiry(req.getInsuranceExpiry());
    compliance.setPermitExpiry(req.getPermitExpiry());
    compliance.setPollutionCertificate(req.isPollutionCertificate());

    busComplianceRepo.save(compliance);

    // 4️⃣ GENERATE SEATS
    generateSeatsForBus(savedBus);

    // 5️⃣ UPDATE REQUEST STATUS
    req.setStatus(RequestStatus.APPROVED);
    req.setAdminMessage("Bus approved");
    busRequestRepository.save(req);
}



@Transactional
public void denyBus(Long requestId, String reason) {
    BusRequest req = busRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Bus request not found"));

    if (req.getStatus() != RequestStatus.PENDING)
        throw new RuntimeException("Already processed");

    req.setStatus(RequestStatus.REJECTED);
    req.setAdminMessage(reason);

    busRequestRepository.save(req); // ✅ REQUIRED
}





    /* =========================================================
       ADD BUS (ADMIN ONLY – DIRECT)
       ========================================================= */

    @Transactional
    public Bus addBus(Bus bus) {

        Bus savedBus = busRepository.save(bus);

        List<BusSeat> seats = new ArrayList<>();

        int seatCount = bus.getTotalSeats();
        String layout = bus.getLayout();

        char[] columns = layout.equals("2+2")
                ? new char[]{'A','B','C','D'}
                : new char[]{'A','B','C'};

        int seatsPerRow = columns.length;
        int totalRows = (int) Math.ceil((double) seatCount / seatsPerRow);

        int row = 1;
        int index = 0;

        for (int i = 1; i <= seatCount; i++) {

            BusSeat seat = new BusSeat();
            seat.setBus(savedBus);
            seat.setSeatNumber(row + String.valueOf(columns[index]));
            seat.setSeatPosition(String.valueOf(columns[index]));
            seat.setSeatType(bus.getSeatType());
            seat.setSeatLevel("LOWER");
            seat.setSeatRow(String.valueOf(row));
            seat.setSeatBatch(batchByRow(row, totalRows));

            seats.add(seat);

            index++;
            if (index == columns.length) {
                index = 0;
                row++;
            }
        }

        busSeatRepository.saveAll(seats);
        return savedBus;
    }

    /* =================== UPDATE BUS =================== */

    public Bus updateBus(Long id, Bus updatedBus) {

        return busRepository.findById(id).map(bus -> {

            bus.setBusNo(updatedBus.getBusNo());
            bus.setBusName(updatedBus.getBusName());
            bus.setBusType(updatedBus.getBusType());
            bus.setSeatType(updatedBus.getSeatType());
            bus.setLayout(updatedBus.getLayout());
            bus.setTotalSeats(updatedBus.getTotalSeats());

            return busRepository.save(bus);

        }).orElseThrow(() -> new RuntimeException("Bus not found"));
    }

    /* =================== PATCH BUS =================== */

    @Transactional
    public Bus patchBus(Long id, Map<String, Object> updates) {

        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        updates.forEach((key, value) -> {
            switch (key) {
                case "busNo" -> bus.setBusNo(value.toString());
                case "busName" -> bus.setBusName(value.toString());
                case "busType" -> bus.setBusType(value.toString());
                case "seatType" -> bus.setSeatType(value.toString());
                case "layout" -> bus.setLayout(value.toString());
                case "totalSeats" -> bus.setTotalSeats(Integer.parseInt(value.toString()));
            }
        });

        return busRepository.save(bus);
    }

    /* =================== DELETE BUS =================== */

    @Transactional
    public String deleteBus(Long id) {

        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        tripRepository.deleteAll(tripRepository.findByBus_Id(bus.getId()));
        busSeatRepository.deleteAllByBus_Id(bus.getId());
        busRepository.delete(bus);

        return "Bus deleted";
    }

    /* =================== GET BUS =================== */

    public Bus getBusById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found"));
    }

    public Bus getBusByIdentifier(String busNo, String busName) {

        if (busNo != null && !busNo.isBlank())
            return busRepository.findByBusNo(busNo)
                    .orElseThrow(() -> new RuntimeException("Bus not found"));

        if (busName != null && !busName.isBlank())
            return busRepository.findByBusName(busName)
                    .orElseThrow(() -> new RuntimeException("Bus not found"));

        throw new RuntimeException("Provide busNo or busName");
    }

    /* =================== LIST & SEARCH =================== */

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public List<Bus> searchBuses(String source, String destination, LocalDate date) {

        List<Trip> trips = date != null
                ? tripRepository.findBySourceAndDestinationAndTravelDate(source, destination, date)
                : tripRepository.findBySourceAndDestinationAndTripType(source, destination, TripType.DAILY);

        return trips.stream()
                .map(Trip::getBus)
                .distinct()
                .collect(Collectors.toList());
    }

    /* =================== HELPERS =================== */

/* =================== HELPER METHODS =================== */

private int seatsPerRow(String layout) {
    return switch (layout) {
        case "2+2" -> 4;
        case "2+1" -> 3;
        case "2+3" -> 5;
        default -> throw new RuntimeException("❌ Invalid layout: " + layout);
    };
}

private String seaterPosition(String layout, int col) {

    if ("2+2".equals(layout)) {
        return (col == 0 || col == 3) ? "WINDOW" : "MIDDLE";
    }

    if ("2+1".equals(layout)) {
        return (col == 0 || col == 2) ? "WINDOW" : "MIDDLE";
    }

    if ("2+3".equals(layout)) {
        return switch (col) {
            case 0, 4 -> "WINDOW";
            case 2 -> "AISLE";
            default -> "MIDDLE";
        };
    }

    return "UNKNOWN";
}


    private String batchByRow(int row, int totalRows) {

        int base = totalRows / 3;
        int extra = totalRows % 3;

        int batch1End = base + (extra > 0 ? 1 : 0);
        int batch2End = batch1End + base + (extra > 1 ? 1 : 0);

        if (row <= batch1End) return "BATCH-1";
        if (row <= batch2End) return "BATCH-2";
        return "BATCH-3";
    }



    /* =================== SEAT GENERATION =================== */
@Transactional
public void generateSeatsForBus(Bus bus) {

    String seatType = bus.getSeatType().toUpperCase(); // SEATER / SLEEPER
    String layout = bus.getLayout();                   // 2+2 / 2+1 / 2+3
    int totalSeats = bus.getTotalSeats();

    int seatsPerRow = seatsPerRow(layout);
    List<BusSeat> seats = new ArrayList<>();

    if ("SEATER".equals(seatType)) {
        generateSeaterSeats(bus, seats, layout, seatsPerRow, totalSeats);
    } else if ("SLEEPER".equals(seatType)) {
        generateSleeperSeats(bus, seats, layout, seatsPerRow, totalSeats);
    } else {
        throw new RuntimeException("❌ Invalid seat type");
    }

    busSeatRepository.saveAll(seats);
}

/* =================== SEATER =================== */
private void generateSeaterSeats(
        Bus bus,
        List<BusSeat> seats,
        String layout,
        int seatsPerRow,
        int totalSeats
) {

    int totalRows = (int) Math.ceil((double) totalSeats / seatsPerRow);

    for (int row = 1; row <= totalRows; row++) {
        for (int col = 0; col < seatsPerRow; col++) {

            if (seats.size() >= totalSeats) break;

            BusSeat seat = new BusSeat();
            seat.setBus(bus);
            seat.setSeatNumber(row + String.valueOf((char) ('A' + col)));
            seat.setSeatRow(String.valueOf(row)); 
            seat.setSeatType("SEATER");
            seat.setSeatLevel("LOWER");
            seat.setSeatPosition(seaterPosition(layout, col));
            seat.setSeatBatch(batchByRow(row, totalRows));

            seats.add(seat);
        }
    }
}

/* =================== SLEEPER =================== */
private void generateSleeperSeats(
        Bus bus,
        List<BusSeat> seats,
        String layout,
        int seatsPerRow,
        int totalSeats
) {

    int halfSeats = totalSeats / 2;
    int rowsPerLevel = halfSeats / seatsPerRow;

    for (String level : List.of("LOWER", "UPPER")) {
        for (int row = 1; row <= rowsPerLevel; row++) {
            for (int col = 0; col < seatsPerRow; col++) {

                BusSeat seat = new BusSeat();
                seat.setBus(bus);
                seat.setSeatNumber(
                        row + String.valueOf((char) ('A' + col)) +
                                (level.equals("UPPER") ? " U" : " L")
                );
                seat.setSeatRow(String.valueOf(row));
                seat.setSeatType("SLEEPER");
                seat.setSeatLevel(level);
                seat.setSeatPosition(level);
                seat.setSeatBatch(batchByRow(row, rowsPerLevel));

                seats.add(seat);
            }
        }
    }
}

}
