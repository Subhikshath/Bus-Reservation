package mini.projectt.BusReservation.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import mini.projectt.BusReservation.dto.FieldChangeDTO;
import mini.projectt.BusReservation.dto.adminDTO.TripDTO;
import mini.projectt.BusReservation.model.trip.Trip;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class TripDiffUtil {

    public static Map<String, FieldChangeDTO> calculateDiff(
            Trip oldTrip,
            TripDTO newTrip
    ) {

        Map<String, FieldChangeDTO> diff = new HashMap<>();

        compare(diff, "source", oldTrip.getSource(), newTrip.getSource());
        compare(diff, "destination", oldTrip.getDestination(), newTrip.getDestination());
        compare(diff, "departureTime", oldTrip.getDepartureTime(), newTrip.getDepartureTime());
        compare(diff, "arrivalTime", oldTrip.getArrivalTime(), newTrip.getArrivalTime());
        compare(diff, "price", oldTrip.getPrice(), newTrip.getPrice());
        compare(diff, "tripType", oldTrip.getTripType(), newTrip.getTripType());
        compare(diff, "travelDate", oldTrip.getTravelDate(), newTrip.getTravelDate());

        return diff;
    }

    private static void compare(
            Map<String, FieldChangeDTO> map,
            String field,
            Object oldVal,
            Object newVal
    ) {
        if (newVal != null && !Objects.equals(oldVal, newVal)) {
            map.put(field, new FieldChangeDTO(oldVal, newVal));
        }
    }
}
