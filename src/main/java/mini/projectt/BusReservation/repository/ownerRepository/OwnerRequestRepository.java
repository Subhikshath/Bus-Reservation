package mini.projectt.BusReservation.repository.ownerRepository;

import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.model.owner.OwnerRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OwnerRequestRepository extends JpaRepository<OwnerRequest, Long> {

    // 🔹 ADMIN: get all pending requests
    List<OwnerRequest> findByStatus(RequestStatus status);

    // 🔹 USER / OWNER: get their own request
    Optional<OwnerRequest> findByUser(User user);

    // 🔹 Prevent duplicate pending requests
    boolean existsByUserAndStatus(User user, RequestStatus status);
}
