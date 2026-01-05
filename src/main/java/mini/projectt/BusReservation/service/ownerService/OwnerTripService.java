package mini.projectt.BusReservation.service.ownerService;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.TripSummaryDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerCancellationDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerTripAnalyticsDTO;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.TripRepository;

@Service
@RequiredArgsConstructor
public class OwnerTripService {

    private final TripRepository tripRepo;
    private final BookingRepository bookingRepo;

    /* ================= ALL TRIPS (OWNER SAFE) ================= */

 public List<TripSummaryDTO> getTrips(Long ownerId) {

        return tripRepo.findByBusOwnerId(ownerId)
                .stream()
                .map(t -> new TripSummaryDTO(
                        t.getId(),
                        t.getSource(),
                        t.getDestination(),
                        t.getDepartureTime().toString(),
                        t.getArrivalTime().toString()
                ))
                .toList();
    }

    /* ================= TRIP ANALYTICS ================= */

   public OwnerTripAnalyticsDTO tripAnalytics(Long ownerId, Long tripId) {

    Trip trip = tripRepo.findByIdAndBusOwnerId(tripId, ownerId)
            .orElseThrow(() -> new RuntimeException("Trip not found"));

    long confirmed = bookingRepo.countConfirmedByTrip(tripId);
    long cancelled = bookingRepo.countCancelledByTrip(tripId);
    double revenue = bookingRepo.sumConfirmedRevenueByTrip(tripId);

    int totalSeats = tripRepo.findTotalSeatsByTrip(tripId, ownerId);
    double occupancy = totalSeats == 0 ? 0 : (confirmed * 100.0 / totalSeats);

    int score = (int) (confirmed * 2 - cancelled);

    return new OwnerTripAnalyticsDTO(
            confirmed,
            cancelled,
            revenue,
            occupancy,
            score
    );
}


    /* ================= TRIP CANCELLATIONS ================= */

   public List<OwnerCancellationDTO> tripCancellations(Long ownerId, Long tripId) {

    return bookingRepo.findCancelledByTripAndOwner(ownerId, tripId)
            .stream()
            .map(b -> new OwnerCancellationDTO(
                    b.getId(),
                    b.getUser().getEmail(),
                    b.getSeatNumber(),
                    b.getCancelReason(),
                    b.getCancelTime() != null ? b.getCancelTime().toString() : null
            ))
            .toList();
}


}
