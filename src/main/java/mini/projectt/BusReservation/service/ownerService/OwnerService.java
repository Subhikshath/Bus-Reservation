package mini.projectt.BusReservation.service.ownerService;

import jakarta.transaction.Transactional;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO;
import mini.projectt.BusReservation.model.auth.User;
import mini.projectt.BusReservation.model.enums.RequestStatus;
import mini.projectt.BusReservation.model.owner.Owner;
import mini.projectt.BusReservation.model.owner.OwnerRequest;
import mini.projectt.BusReservation.repository.UserRepository;
import mini.projectt.BusReservation.repository.ownerRepository.OwnerRepository;
import mini.projectt.BusReservation.repository.ownerRepository.OwnerRequestRepository;
import mini.projectt.BusReservation.service.MessageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OwnerService {

    @Autowired
    private OwnerRequestRepository ownerRequestRepo;

    @Autowired
    private OwnerRepository ownerRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private MessageService messageService;

    /* ================= USER → OWNER REQUEST ================= */

    public void submitOwnerRequest(String email, OwnerRequest req) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // prevent duplicate pending requests
        if (ownerRequestRepo.existsByUserAndStatus(user, RequestStatus.PENDING)) {
            throw new RuntimeException("Owner request already pending");
        }

        req.setUser(user);
        req.setStatus(RequestStatus.PENDING);
        ownerRequestRepo.save(req);
    }

    /* ================= ADMIN VIEW ================= */
public List<OwnerRequestDTO> getAllRequests() {
    return ownerRequestRepo.findAll()
            .stream()
            .map(r -> new OwnerRequestDTO(
                    r.getId(),
                    "OWNER_REQUEST",
                    r.getStatus(),
                    r.getCreatedAt(),
                    r.getUpdatedAt()   // ✅ SAFE & EXISTS
            ))
            .toList();
}



    /* ================= ADMIN APPROVE ================= */

    @Transactional
    public void approveOwnerRequest(Long requestId) {

        OwnerRequest req = ownerRequestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Owner request not found"));

        // Only PENDING requests can be approved
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Request already processed");
        }

        // User should not already be an owner
        if (ownerRepo.findByUser(req.getUser()).isPresent()) {
            throw new RuntimeException("User is already an owner");
        }

        // Create owner
        Owner owner = new Owner();
        owner.setUser(req.getUser());
        owner.setCompanyName(req.getCompanyName());
        owner.setCompanyAddress(req.getCompanyAddress());
        owner.setGstNumber(req.getGstNumber());
        owner.setActive(true);

        ownerRepo.save(owner);

        // Update user role
        User user = req.getUser();
        user.setRole("ROLE_OWNER");
        userRepo.save(user);

        // Update request status
        req.setStatus(RequestStatus.APPROVED);
        ownerRequestRepo.save(req);
    }

    /* ================= ADMIN DENY ================= */

    @Transactional
public void denyOwnerRequest(Long requestId) {

    OwnerRequest req = ownerRequestRepo.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Owner request not found"));

    if (req.getStatus() != RequestStatus.PENDING) {
        throw new RuntimeException("Request already processed");
    }

    req.setStatus(RequestStatus.REJECTED);
    ownerRequestRepo.save(req);
}

}
