package mini.projectt.BusReservation.service.userService;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.userDTO.RecycleBinTripDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.user.UserTripVisibility;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.repository.UserTripVisibilityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRecycleBinService {

    private final UserRepository userRepo;
    private final UserTripVisibilityRepository visibilityRepo;

    public void moveToRecycleBin(String email, String bookingCode) {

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

    public List<RecycleBinTripDTO> getRecycleBin(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return visibilityRepo.findByUserIdAndDeletedTrue(user.getId())
                .stream()
                .map(v -> new RecycleBinTripDTO(
                        v.getBookingCode(),
                        v.getDeletedAt()
                ))
                .toList();
    }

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
}
