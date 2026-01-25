package mini.projectt.BusReservation.service.trip;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mini.projectt.BusReservation.dto.trip.TripDetailsResponseDTO;
import mini.projectt.BusReservation.model.bus.Bus;
import mini.projectt.BusReservation.model.bus.BusFeature;
import mini.projectt.BusReservation.model.bus.BusImage;
import mini.projectt.BusReservation.model.trip.Trip;
import mini.projectt.BusReservation.repository.TripRepository;

@Service
@Transactional(readOnly = true)
public class TripDetailsService {

    private final TripRepository tripRepository;

    public TripDetailsService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    public TripDetailsResponseDTO getTripDetails(Long tripId) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        Bus bus = trip.getBus();
        BusFeature feature = bus.getBusFeature();

        List<String> imageUrls = bus.getImages()
                .stream()
                .map(BusImage::getImageUrl)
                .toList();

        return new TripDetailsResponseDTO(
                trip.getId(),

                bus.getBusName(),
                bus.getBusType(),
                bus.getSeatType(),
                bus.getTotalSeats(),

                trip.getSource(),
                trip.getDestination(),
                trip.getDepartureTime(),
                trip.getPrice(),

                imageUrls,

                feature.isWifi(),
                feature.isChargingPoint(),
                feature.isBlanket(),
                feature.isWaterBottle(),
                feature.isCctv(),
                feature.isGps(),

                bus.getOwner().getUser().getName(),
                bus.getOwner().getUser().getEmail()
        );
    }
}
