package mini.projectt.BusReservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import mini.projectt.BusReservation.enums.BusStatus;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.owner.Owner;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {

    boolean existsByBusNo(String busNo);

    boolean existsByBusName(String busName);

    Optional<Bus> findByBusNo(String busNo);

    Optional<Bus> findByBusName(String busName);

    Optional<Bus> findByBusNoOrBusName(String busNo, String busName);

    List<Bus> findByOwner(Owner owner);

    List<Bus> findByOwnerId(Long ownerId);

    
    
    @Modifying
@Query("""
    UPDATE Bus b
    SET b.status = :status
    WHERE b.owner.id = :ownerId
""")
void updateStatusByOwner(@Param("ownerId") Long ownerId,
                         @Param("status") BusStatus status);


                         Optional<Bus> findByIdAndOwnerId(Long busId, Long ownerId);
}
