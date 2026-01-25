package mini.projectt.BusReservation.repository.ownerRepository;

import mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO;
import mini.projectt.BusReservation.model.bus.BusRequest;
import mini.projectt.BusReservation.model.enums.RequestStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BusRequestRepository extends JpaRepository<BusRequest, Long> {

    List<BusRequest> findByOwnerUserEmail(String email);
 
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

boolean existsByBusNoAndStatus(String busNo, RequestStatus status);

}
