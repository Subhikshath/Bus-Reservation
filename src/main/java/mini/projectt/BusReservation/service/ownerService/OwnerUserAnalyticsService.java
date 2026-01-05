package mini.projectt.BusReservation.service.ownerService;

import java.util.List;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerRouteAnalyticsDTO;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerUserBookingDTO;
import mini.projectt.BusReservation.repository.BookingRepository;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OwnerUserAnalyticsService {

    private final BookingRepository bookingRepo;

    public List<OwnerUserBookingDTO> userBookingHistory(Long ownerId, Long userId) {

        return bookingRepo.findUserBookings(ownerId, userId)
                .stream()
                .map(b -> new OwnerUserBookingDTO(
                        b.getUserId(),
                        b.getBookingCount()
                ))
                .toList();
    }

    public List<OwnerUserBookingDTO> repeatUsers(Long ownerId) {
        return bookingRepo.repeatUsers(ownerId);
    }

    public List<OwnerRouteAnalyticsDTO> routePopularity(Long ownerId) {
        return bookingRepo.routePopularity(ownerId);
    }
}
