package mini.projectt.BusReservation.service.ownerService;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.adminDTO.TripSummaryDTO;
import mini.projectt.BusReservation.dto.ownerDTO.BusSummaryDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerBusAnalyticsDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerBusDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerComplianceDTO;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusCompliance;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.ownerRepository.BusComplianceRepository;
import mini.projectt.BusReservation.repository.BusRepository;
import mini.projectt.BusReservation.repository.TripRepository;

@Service
@RequiredArgsConstructor
public class OwnerBusService {

    private final BusRepository busRepo;
    private final TripRepository tripRepo;
    private final BookingRepository bookingRepo;
    private final BusComplianceRepository complianceRepo;

    public List<OwnerBusDTO> getAllBuses(Long ownerId) {
        return busRepo.findByOwnerId(ownerId).stream().map(bus -> {

            long confirmed = bookingRepo.countConfirmedByBus(bus.getId());
            double revenue = bookingRepo.sumConfirmedRevenueByBus(bus.getId());

            double occupancy = bus.getTotalSeats() == 0
                    ? 0
                    : (confirmed * 100.0 / bus.getTotalSeats());

            return new OwnerBusDTO(
                    bus.getId(),
                    bus.getBusName(),
                    bus.isActive(),
                    tripRepo.countByBusId(bus.getId()),
                    revenue,
                    occupancy
            );
        }).toList();
    }



     public void updateBusStatus(Long ownerId, Long busId, boolean active) {

        Bus bus = busRepo.findByIdAndOwnerId(busId, ownerId)
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        bus.setActive(active);   // ✅ THIS is correct
    }

    public OwnerBusAnalyticsDTO getBusAnalytics(Long ownerId, Long busId) {

    Bus bus = busRepo.findByIdAndOwnerId(busId, ownerId)
            .orElseThrow(() -> new RuntimeException("Bus not found"));

    List<Trip> trips = tripRepo.findByBusId(busId);

    BusSummaryDTO busDTO = new BusSummaryDTO(
            bus.getId(),
           bus.getBusNo(),
            bus.getBusType(),
            bus.isActive()
    );

    List<TripSummaryDTO> tripDTOs = trips.stream()
            .map(t -> new TripSummaryDTO(
                    t.getId(),
                    t.getSource(),
                    t.getDestination(),
                    t.getDepartureTime().toString(),
                    t.getArrivalTime().toString()
            ))
            .toList();

    return new OwnerBusAnalyticsDTO(
            busDTO,
            tripDTOs,
            bookingRepo.countByBus(busId),
            bookingRepo.sumConfirmedRevenueByBus(busId)
    );
}


    public OwnerComplianceDTO getCompliance(Long ownerId, Long busId) {

        // Ensure bus belongs to owner
        busRepo.findByIdAndOwnerId(busId, ownerId)
                .orElseThrow(() -> new RuntimeException("Unauthorized access"));

        BusCompliance compliance = complianceRepo.findByBus_Id(busId)
                .orElseThrow(() -> new RuntimeException("Compliance not found"));

        return new OwnerComplianceDTO(
                compliance.getRcExpiry(),
                compliance.getInsuranceExpiry(),
                compliance.getPermitExpiry()
        );
    }
}
