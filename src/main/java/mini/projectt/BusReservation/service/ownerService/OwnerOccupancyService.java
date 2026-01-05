package mini.projectt.BusReservation.service.ownerService;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerOccupancyDTO;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.TripRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OwnerOccupancyService {

    private final TripRepository tripRepo;
    private final BookingRepository bookingRepo;

    public OwnerOccupancyDTO tripOccupancy(Long ownerId, Long tripId) {

        Trip trip = tripRepo.findByIdAndBusOwnerId(tripId, ownerId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        long confirmed = bookingRepo.countConfirmedByTrip(tripId);
        long cancelled = bookingRepo.countCancelledByTrip(tripId);

        int totalSeats = trip.getBus().getTotalSeats();
        double occupancy = totalSeats == 0 ? 0 : (confirmed * 100.0 / totalSeats);

        return new OwnerOccupancyDTO(
                tripId,
                totalSeats,
                confirmed,
                cancelled,
                occupancy
        );
    }

    public OwnerOccupancyDTO busOccupancy(Long ownerId, Long busId) {

        long confirmed = bookingRepo.countConfirmedByBus(busId);
        long cancelled = bookingRepo.countCancelledByBus(busId);

        int totalSeats = tripRepo.findBus(busId).getTotalSeats();
        double occupancy = totalSeats == 0 ? 0 :
                (confirmed * 100.0) / totalSeats;

        return new OwnerOccupancyDTO(
                null,
                totalSeats,
                confirmed,
                cancelled,
                occupancy
        );
    }
}
