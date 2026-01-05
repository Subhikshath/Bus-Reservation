package mini.projectt.BusReservation.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mini.projectt.BusReservation.model.owner.OwnerRemovalAudit;

public interface OwnerRemovalAuditRepository extends JpaRepository<OwnerRemovalAudit, Long> {
    @Query("""
    SELECT a FROM OwnerRemovalAudit a
    WHERE a.cleanupAt <= :now AND a.status = 'PENDING'
""")
List<OwnerRemovalAudit> findExpired(@Param("now") LocalDateTime now);

    
}
