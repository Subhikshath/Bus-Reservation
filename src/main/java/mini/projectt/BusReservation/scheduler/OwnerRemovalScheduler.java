package mini.projectt.BusReservation.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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

@Component
@RequiredArgsConstructor
public class OwnerRemovalScheduler {

    private final OwnerRemovalAuditRepository auditRepo;
    private final OwnerRepository ownerRepo;
    private final BusRepository busRepo;

    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void finalizeRemoval() {

        List<OwnerRemovalAudit> audits =
                auditRepo.findExpired(LocalDateTime.now());

        for (OwnerRemovalAudit audit : audits) {

            Owner owner = ownerRepo.findById(audit.getOwnerId()).get();
            owner.setStatus(OwnerStatus.REMOVED);
            owner.setRemovedAt(LocalDateTime.now());

            ownerRepo.save(owner);

            busRepo.updateStatusByOwner(owner.getId(), BusStatus.REMOVED);

            audit.setStatus(AuditStatus.COMPLETED);
            auditRepo.save(audit);
        }
    }
}

