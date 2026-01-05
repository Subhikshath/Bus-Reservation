package mini.projectt.BusReservation.service;

import java.time.LocalDateTime;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.enums.AuditStatus;
import mini.projectt.BusReservation.enums.BusStatus;
import mini.projectt.BusReservation.enums.OwnerStatus;
import mini.projectt.BusReservation.model.owner.Owner;
import mini.projectt.BusReservation.model.owner.OwnerRemovalAudit;
import mini.projectt.BusReservation.repository.BusRepository;
import mini.projectt.BusReservation.repository.OwnerRemovalAuditRepository;
import mini.projectt.BusReservation.repository.ownerRepository.OwnerRepository;
import mini.projectt.BusReservation.security.CustomUserDetails;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminOwnerService {

    private final OwnerRepository ownerRepo;
    private final BusRepository busRepo;
    private final OwnerRemovalAuditRepository auditRepo;

    public void removeOwner(Long ownerId, String reason, Authentication auth) {

        Owner owner = ownerRepo.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        owner.setStatus(OwnerStatus.RESTRICTED);
        owner.setRemovalReason(reason);
        owner.setRemovalRequestedAt(LocalDateTime.now());

        ownerRepo.save(owner);

        // Restrict all buses
        busRepo.updateStatusByOwner(ownerId, BusStatus.RESTRICTED);

        OwnerRemovalAudit audit = new OwnerRemovalAudit();
        audit.setOwnerId(ownerId);
        audit.setAdminUserId(
                ((CustomUserDetails) auth.getPrincipal()).getUser().getId()
        );
        audit.setReason(reason);
        audit.setRemovalRequestedAt(LocalDateTime.now());
        audit.setCleanupAt(LocalDateTime.now().plusDays(10));
        audit.setStatus(AuditStatus.PENDING);

        auditRepo.save(audit);
    }
}

