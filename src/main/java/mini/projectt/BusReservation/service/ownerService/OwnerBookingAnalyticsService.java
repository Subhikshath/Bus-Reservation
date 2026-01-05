package mini.projectt.BusReservation.service.ownerService;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerBookingDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerBookingRatioDTO;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.repository.BookingRepository;

@Service
@RequiredArgsConstructor
public class OwnerBookingAnalyticsService {

    private final BookingRepository bookingRepo;

    public List<OwnerBookingDTO> allBookings(Long ownerId) {

    return bookingRepo.findByOwner(ownerId)
            .stream()
            .map(b -> new OwnerBookingDTO(
                    b.getId(),
                    b.getUser().getEmail(),
                    b.getTrip().getBus().getBusNo(),
                    b.getTrip().getSource(),
                    b.getTrip().getDestination(),
                    b.getPrice(),
                    b.getStatus()
            ))
            .toList();
}



    public OwnerBookingRatioDTO bookingRatio(Long ownerId) {
        return new OwnerBookingRatioDTO(
                bookingRepo.countConfirmed(ownerId),
                bookingRepo.countCancelled(ownerId),
                bookingRepo.countHold(ownerId)
        );
    }

    public List<Bookings> seatHolds(Long ownerId) {
        return bookingRepo.findHoldBookings(ownerId);
    }

    public List<Object[]> cancelReasons(Long ownerId) {
        return bookingRepo.groupCancelReasons(ownerId);
    }
}
