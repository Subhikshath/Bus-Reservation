package mini.projectt.BusReservation.repository.ownerRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import mini.projectt.BusReservation.model.trip.TripRequest;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.model.owner.Owner;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRequestRepository extends JpaRepository<TripRequest, Long> {

    List<TripRequest> findByStatus(RequestStatus status);

    List<TripRequest> findByBus_Id(Long busId);

    List<TripRequest> findByOwner_Id(Long ownerId);

    List<TripRequest> findByOwner_IdAndStatus(Long ownerId, RequestStatus status);

    List<TripRequest> findByBus_IdAndStatus(Long busId, RequestStatus status);
    @Query("""
SELECT new mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO(
    r.id,
    'TRIP_REQUEST',
    r.status,
    r.createdAt,
    NULL
)
FROM TripRequest r
WHERE r.owner.id = :ownerId
""")
List<OwnerRequestDTO> findByOwnerId(@Param("ownerId") Long ownerId);

   @Query("""
        SELECT new mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO(
            r.id,
            'TRIP_REQUEST',
            r.status,
            r.createdAt,
            NULL
        )
        FROM TripRequest r
        WHERE r.owner.id = :ownerId
    """)
    List<OwnerRequestDTO> findTripRequests(Long ownerId);

     @Query("""
        SELECT r
        FROM TripRequest r
        WHERE r.owner.id = :ownerId
          AND r.status = 'PENDING'
    """)
    List<TripRequest> findAlerts(@Param("ownerId") Long ownerId);

     
}
