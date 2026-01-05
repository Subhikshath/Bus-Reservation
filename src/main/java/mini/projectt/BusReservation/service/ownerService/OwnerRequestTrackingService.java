package mini.projectt.BusReservation.service.ownerService;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerRequestDTO;
import mini.projectt.BusReservation.repository.ownerRepository.BusRequestRepository;
import mini.projectt.BusReservation.repository.ownerRepository.BusUpdateRequestRepository;
import mini.projectt.BusReservation.repository.ownerRepository.TripRequestRepository;

@Service
@RequiredArgsConstructor
public class OwnerRequestTrackingService {

    private final BusRequestRepository busRequestRepo;
    private final TripRequestRepository tripRequestRepo;
    private final BusUpdateRequestRepository busUpdateRepo;

    public List<OwnerRequestDTO> busRequests(Long ownerId) {
        return busRequestRepo.findByOwnerId(ownerId);
    }

public List<OwnerRequestDTO> tripRequests(Long ownerId) {
    return tripRequestRepo.findByOwnerId(ownerId);
}

    public List<OwnerRequestDTO> busUpdateRequests(Long ownerId) {
        return busUpdateRepo.findByOwnerId(ownerId);
    }
}
