// package mini.projectt.BusReservation.repository;

// import mini.projectt.BusReservation.dto.BusUpdateAdminDTO;
// import mini.projectt.BusReservation.model.bus.Bus;
// import mini.projectt.BusReservation.model.bus.BusUpdateRequest;
// import mini.projectt.BusReservation.model.enums.RequestStatus;
// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;

// import java.util.List;
// import java.util.Optional;

// public interface BusUpdateRequestRepository extends JpaRepository<BusUpdateRequest, Long> {

//     /* ================= ADMIN ================= */

//     // View all pending requests
//     List<BusUpdateRequest> findByStatus(RequestStatus status);

//     // Fetch a specific pending request
//     Optional<BusUpdateRequest> findByIdAndStatus(Long id, RequestStatus status);

//     /* ================= OWNER ================= */

//     // Check if bus already has a pending update
//     boolean existsByBusAndStatus(Bus bus, RequestStatus status);

//     // View requests for a specific bus
//     List<BusUpdateRequest> findByBus(Bus bus);

//     /* ================= ADMIN DASHBOARD ================= */

//     @Query("""
//         SELECT new mini.projectt.BusReservation.dto.BusUpdateAdminDTO(
//             r.id,
//             b.id,
//             b.busName,
//             u.name,
//             u.email,
//             r.status,
//             r.updatePayload,
//             r.requestedAt
//         )
//         FROM BusUpdateRequest r
//         JOIN r.bus b
//         JOIN r.owner o
//         JOIN o.user u
//         ORDER BY r.requestedAt DESC
//     """)
//     List<BusUpdateAdminDTO> findAllForAdmin();
// }




package mini.projectt.BusReservation.repository.ownerRepository;

import mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusUpdateRequest;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BusUpdateRequestRepository extends JpaRepository<BusUpdateRequest, Long> {

    /* ================= ADMIN ================= */

    List<BusUpdateRequest> findByStatus(RequestStatus status);
Optional<BusUpdateRequest> findByBusAndStatus(Bus bus, RequestStatus status);

    Optional<BusUpdateRequest> findByIdAndStatus(Long id, RequestStatus status);

    /* ================= OWNER ================= */

    boolean existsByBusAndStatus(Bus bus, RequestStatus status);

    List<BusUpdateRequest> findByBus(Bus bus);

@Query("""
    SELECT new mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO(
        r.id,
        'BUS_UPDATE',
        r.status,
        r.createdAt,
        r.actionedAt
    )
    FROM BusUpdateRequest r
    WHERE r.owner.id = :ownerId
""")
List<OwnerRequestDTO> findByOwnerId(@Param("ownerId") Long ownerId);

}
