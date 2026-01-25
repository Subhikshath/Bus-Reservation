package mini.projectt.BusReservation.service.search;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mini.projectt.BusReservation.dto.search.BusSearchRequestDTO;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.TripRepository;
import mini.projectt.BusReservation.specification.TripSpecification;

@Service
@Transactional(readOnly = true)
public class TripSearchService {

    private final TripRepository tripRepository;

    public TripSearchService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    public List<Trip> searchTrips(BusSearchRequestDTO dto) {

        // ✅ TRAVEL DATE FALLBACK FIX
        BusSearchRequestDTO finalDto = applyDefaultTravelDate(dto);

        return tripRepository.findAll(
                TripSpecification.search(finalDto)
        );
    }

    private BusSearchRequestDTO applyDefaultTravelDate(BusSearchRequestDTO dto) {

        if (dto.travelDate() != null) {
            return dto;
        }

        return new BusSearchRequestDTO(
                dto.source(),
                dto.destination(),
                LocalDate.now(),   // ✅ DEFAULT = TODAY
                dto.minPrice(),
                dto.maxPrice(),
                dto.fromTime(),
                dto.toTime(),
                dto.busType(),
                dto.seatType(),
                dto.wifi(),
                dto.chargingPoint(),
                dto.blanket(),
                dto.waterBottle(),
                dto.cctv(),
                dto.gps()
        );
    }
}
