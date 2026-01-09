package mini.projectt.BusReservation.service.userService;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.DeletedTripDTO;
import mini.projectt.BusReservation.dto.userDTO.UserTripDTO;
import mini.projectt.BusReservation.dto.userDTO.UserTripDetailsDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.model.user.UserTripVisibility;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.repository.UserTripVisibilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserTripHistoryService {

    private final UserRepository userRepo;
    private final BookingRepository bookingRepo;
    private final UserTripVisibilityRepository visibilityRepo;

    /* ================= VISIBLE TRIPS ================= */

    public List<UserTripDTO> getVisibleTrips(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepo.findVisibleTrips(user.getId());
    }

    /* ================= SOFT DELETE ================= */

    public void softDeleteTrip(String email, String bookingCode) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserTripVisibility visibility =
                visibilityRepo.findByUserIdAndBookingCode(user.getId(), bookingCode)
                        .orElse(new UserTripVisibility());

        visibility.setUserId(user.getId());
        visibility.setBookingCode(bookingCode);
        visibility.setDeleted(true);
        visibility.setDeletedAt(LocalDateTime.now());

        visibilityRepo.save(visibility);
    }

    /* ================= RECYCLE BIN ================= */

    public List<DeletedTripDTO> getDeletedTrips(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return visibilityRepo.findByUserIdAndDeletedTrue(user.getId())
                .stream()
                .map(v -> new DeletedTripDTO(
                        v.getBookingCode(),
                        v.getDeletedAt()
                ))
                .toList();
    }

    /* ================= RESTORE ================= */

    public void restoreTrip(String email, String bookingCode) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserTripVisibility visibility =
                visibilityRepo.findByUserIdAndBookingCode(user.getId(), bookingCode)
                        .orElseThrow(() -> new RuntimeException("Trip not found"));

        visibility.setDeleted(false);
        visibility.setDeletedAt(null);

        visibilityRepo.save(visibility);
    }


   @Transactional(readOnly = true)
public UserTripDetailsDTO getTripDetails(String email, String bookingCode) {

    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    List<Bookings> bookings =
            bookingRepo.findAllByBookingCode(bookingCode);

    if (bookings.isEmpty()) {
        throw new RuntimeException("Invalid booking code");
    }

    // 🔐 Security check
    if (!bookings.get(0).getUser().getId().equals(user.getId())) {
        throw new RuntimeException("Unauthorized access");
    }

    Bookings first = bookings.get(0);
    Trip trip = first.getTrip();
    Bus bus = trip.getBus();

    List<UserTripDetailsDTO.SeatDTO> seatDTOs =
            bookings.stream()
                    .map(b -> new UserTripDetailsDTO.SeatDTO(
                            b.getSeatNumber(),
                            b.getPrice(),
                            b.getPassengerGender()
                    ))
                    .toList();

    double totalAmount =
            bookings.stream().mapToDouble(Bookings::getPrice).sum();

    return new UserTripDetailsDTO(
            bookingCode,
            first.getBookingDate(),
            first.getStatus(),

            new UserTripDetailsDTO.TripDTO(
                    trip.getSource(),
                    trip.getDestination(),
                    trip.getTravelDate(),
                    trip.getDepartureTime(),
                    trip.getArrivalTime()
            ),

            new UserTripDetailsDTO.BusDTO(
                    bus.getBusName(),
                    bus.getBusType(),
                    bus.getBusNo()
            ),

            seatDTOs,
            totalAmount
    );
}

}
