package mini.projectt.BusReservation.repository.ownerRepository;

import mini.projectt.BusReservation.dto.ownerDTO.OwnerDashboardDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.owner.Owner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findByUserEmail(String email);
 Optional<Owner> findByUser(User user);



 
    @Query("""
        SELECT new mini.projectt.BusReservation.dto.ownerDTO.OwnerDashboardDTO(
            o.id,
            u.name,
            u.phone,
            u.email,
            o.companyName,
            o.companyAddress,
            o.gstNumber,
            o.active,
            COUNT(b.id)
        )
        FROM Owner o
        JOIN o.user u
        LEFT JOIN o.buses b
        GROUP BY o.id, u.name, u.phone, u.email,
                 o.companyName, o.companyAddress,
                 o.gstNumber, o.active
    """)
  List<OwnerDashboardDTO> getOwnerDashboard();

 Optional<Owner> findByUser_Email(String email);

}
