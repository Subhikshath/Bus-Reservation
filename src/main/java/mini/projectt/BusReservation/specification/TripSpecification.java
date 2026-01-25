package mini.projectt.BusReservation.specification;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.*;
import mini.projectt.BusReservation.dto.search.BusSearchRequestDTO;
import mini.projectt.BusReservation.enums.TripType;
import mini.projectt.BusReservation.model.trip.Trip;

public class TripSpecification {

    public static Specification<Trip> search(BusSearchRequestDTO dto) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            /* =================================================
               🔥 IMPORTANT — FETCH JOIN (Fix image = null issue)
            ================================================== */

            // Fetch bus (instead of simple join)
            Fetch<Trip, ?> busFetch = root.fetch("bus", JoinType.INNER);
            Join<?, ?> busJoin = (Join<?, ?>) busFetch;

            // Fetch bus images (FRONT / BACK / etc.)
            busJoin.fetch("images", JoinType.LEFT);

            // Fetch bus features
            Join<?, ?> featureJoin =
                    busJoin.join("busFeature", JoinType.LEFT);

            // Avoid duplicate trips due to joins
            query.distinct(true);

            /* =================================================
               1️⃣ BASIC REQUIRED FILTERS
            ================================================== */

            predicates.add(cb.equal(root.get("source"), dto.source()));
            predicates.add(cb.equal(root.get("destination"), dto.destination()));

            /* =================================================
               2️⃣ DAILY + ONE_TIME TRIP LOGIC
               - ONE_TIME → must match date
               - DAILY → ignore date
            ================================================== */

            Predicate oneTimeTrip = cb.and(
                    cb.equal(root.get("tripType"), TripType.ONE_TIME),
                    cb.equal(root.get("travelDate"), dto.travelDate())
            );

            Predicate dailyTrip = cb.equal(
                    root.get("tripType"),
                    TripType.DAILY
            );

            predicates.add(cb.or(oneTimeTrip, dailyTrip));

            /* =================================================
               3️⃣ ONLY ACTIVE BUSES
            ================================================== */

            predicates.add(cb.isTrue(busJoin.get("active")));

            /* =================================================
               4️⃣ PRICE FILTER
            ================================================== */

            if (dto.minPrice() != null) {
                predicates.add(cb.ge(root.get("price"), dto.minPrice()));
            }

            if (dto.maxPrice() != null) {
                predicates.add(cb.le(root.get("price"), dto.maxPrice()));
            }

            /* =================================================
               5️⃣ TIME FILTER (Supports NIGHT RANGE)
            ================================================== */

            if (dto.fromTime() != null && dto.toTime() != null) {

                Path<LocalTime> departure = root.get("departureTime");

                // Normal range (10:00 → 18:00)
                if (dto.fromTime().isBefore(dto.toTime())) {
                    predicates.add(
                            cb.between(departure,
                                    dto.fromTime(),
                                    dto.toTime())
                    );
                }
                // Night range (21:00 → 05:00)
                else {
                    predicates.add(
                            cb.or(
                                    cb.between(departure,
                                            dto.fromTime(),
                                            LocalTime.MAX),
                                    cb.between(departure,
                                            LocalTime.MIN,
                                            dto.toTime())
                            )
                    );
                }
            }

            /* =================================================
               6️⃣ BUS TYPE & SEAT TYPE
            ================================================== */

            if (dto.busType() != null) {
                predicates.add(
                        cb.equal(busJoin.get("busType"), dto.busType())
                );
            }

            if (dto.seatType() != null) {
                predicates.add(
                        cb.equal(busJoin.get("seatType"), dto.seatType())
                );
            }

            /* =================================================
               7️⃣ AMENITIES FILTER
               (Only apply if user selected)
            ================================================== */

            addFeature(dto.wifi(), "wifi", cb, featureJoin, predicates);
            addFeature(dto.chargingPoint(), "chargingPoint", cb, featureJoin, predicates);
            addFeature(dto.blanket(), "blanket", cb, featureJoin, predicates);
            addFeature(dto.waterBottle(), "waterBottle", cb, featureJoin, predicates);
            addFeature(dto.cctv(), "cctv", cb, featureJoin, predicates);
            addFeature(dto.gps(), "gps", cb, featureJoin, predicates);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /* =================================================
       🔹 Helper for amenities
    ================================================== */
    private static void addFeature(
            Boolean value,
            String field,
            CriteriaBuilder cb,
            Join<?, ?> join,
            List<Predicate> predicates
    ) {
        if (value != null) {
            predicates.add(cb.equal(join.get(field), value));
        }
    }
}
