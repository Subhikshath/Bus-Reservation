package mini.projectt.BusReservation.service.ownerService;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import mini.projectt.BusReservation.dto.ownerDTO.OwnerAlertDTO;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.repository.ownerRepository.TripRequestRepository;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OwnerAlertService {

    private final TripRequestRepository tripRequestRepo;

    public List<OwnerAlertDTO> alerts(Long ownerId) {

        return tripRequestRepo.findAlerts(ownerId)
                .stream()
                .map(r -> new OwnerAlertDTO(
                        r.getId(),
                        r.getRequestType().name(), // ADD / UPDATE / DELETE
                        r.getStatus().name(),      // PENDING / APPROVED
                        r.getCreatedAt()
                ))
                .toList();
    }
}
