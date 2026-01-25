package mini.projectt.BusReservation.service.seat;

import jakarta.transaction.Transactional;
import mini.projectt.BusReservation.enums.SeatSwapStatus;
import mini.projectt.BusReservation.model.booking.Bookings;
import mini.projectt.BusReservation.model.seat.SeatSwapRequest;
import mini.projectt.BusReservation.repository.BookingRepository;
import mini.projectt.BusReservation.repository.SeatSwapRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class SeatSwapService {

    private final SeatSwapRequestRepository swapRepo;
    private final BookingRepository bookingRepo;

    public SeatSwapService(
            SeatSwapRequestRepository swapRepo,
            BookingRepository bookingRepo
    ) {
        this.swapRepo = swapRepo;
        this.bookingRepo = bookingRepo;
    }

    /* ================= REQUEST SWAP ================= */

    @Transactional
    public Map<String, Object> requestSwap(
            String requesterBookingCode,
            String requesterSeatNumber,
            String targetBookingCode,
            String targetSeatNumber,
            String reason
    ) {

        Bookings requester = bookingRepo
                .findByBookingCodeAndSeatNumber(
                        requesterBookingCode, requesterSeatNumber
                )
                .orElseThrow(() ->
                        new NoSuchElementException("Requester seat booking not found"));

        Bookings target = bookingRepo
                .findByBookingCodeAndSeatNumber(
                        targetBookingCode, targetSeatNumber
                )
                .orElseThrow(() ->
                        new NoSuchElementException("Target seat booking not found"));

        SeatSwapRequest req = new SeatSwapRequest();

        /* ---------- Requester ---------- */
        req.setRequesterUserId(requester.getUser().getId());
        req.setRequesterUserName(requester.getUser().getName());
        req.setRequesterSeatNumber(requester.getSeatNumber());
        req.setRequesterBookingCode(requesterBookingCode);

        /* ---------- Target ---------- */
        req.setTargetUserId(target.getUser().getId());
        req.setTargetUserName(target.getUser().getName());
        req.setTargetSeatNumber(target.getSeatNumber());
        req.setTargetBookingCode(targetBookingCode);

        /* ---------- Trip & Bus ---------- */
        req.setTripId(requester.getTrip().getId());
        req.setSource(requester.getTrip().getSource());
        req.setDestination(requester.getTrip().getDestination());
        req.setTravelDate(requester.getTravelDate());

        req.setBusId(requester.getTrip().getBus().getId());
        req.setBusName(requester.getTrip().getBus().getBusName());

        /* ---------- Meta ---------- */
        req.setReason(reason);
        req.setStatus(SeatSwapStatus.PENDING);
        req.setRequestedAt(LocalDateTime.now());

        swapRepo.save(req);

        return Map.of(
                "success", true,
                "message", "Seat swap request sent successfully"
        );
    }

    /* ================= ACCEPT SWAP ================= */

    @Transactional
    public Map<String, Object> acceptSwap(Long swapId, Long userId) {

        SeatSwapRequest req = swapRepo.findById(swapId)
                .orElseThrow(() ->
                        new NoSuchElementException("Swap request not found"));

        if (!req.getTargetUserId().equals(userId)) {
            return Map.of("success", false, "message", "Unauthorized");
        }

        if (req.getStatus() != SeatSwapStatus.PENDING) {
            return Map.of("success", false, "message", "Request already processed");
        }

        Bookings requester = bookingRepo
                .findByBookingCodeAndSeatNumber(
                        req.getRequesterBookingCode(),
                        req.getRequesterSeatNumber()
                )
                .orElseThrow();

        Bookings target = bookingRepo
                .findByBookingCodeAndSeatNumber(
                        req.getTargetBookingCode(),
                        req.getTargetSeatNumber()
                )
                .orElseThrow();

        /* ---------- Swap Seats ---------- */
        var requesterSeat = requester.getTripSeat();
        var targetSeat = target.getTripSeat();

        requester.setTripSeat(targetSeat);
        requester.setSeatNumber(targetSeat.getSeatNumber());

        target.setTripSeat(requesterSeat);
        target.setSeatNumber(requesterSeat.getSeatNumber());

        bookingRepo.save(requester);
        bookingRepo.save(target);

        req.setStatus(SeatSwapStatus.APPROVED);
        req.setRespondedAt(LocalDateTime.now());
        swapRepo.save(req);

        /* ---------- Auto reject other pending requests ---------- */
        List<SeatSwapRequest> others =
                swapRepo.findByTargetUserIdAndStatus(
                        req.getTargetUserId(),
                        SeatSwapStatus.PENDING
                );

        for (SeatSwapRequest r : others) {
            if (!r.getId().equals(req.getId())) {
                r.setStatus(SeatSwapStatus.REJECTED);
                r.setRespondedAt(LocalDateTime.now());
            }
        }
        swapRepo.saveAll(others);

        return Map.of(
                "success", true,
                "message", "Seat swap completed successfully"
        );
    }

    /* ================= REJECT SWAP ================= */

    @Transactional
    public Map<String, Object> rejectSwap(Long swapId, Long userId) {

        SeatSwapRequest req = swapRepo.findById(swapId)
                .orElseThrow();

        if (!req.getTargetUserId().equals(userId)) {
            return Map.of("success", false, "message", "Unauthorized");
        }

        req.setStatus(SeatSwapStatus.REJECTED);
        req.setRespondedAt(LocalDateTime.now());
        swapRepo.save(req);

        return Map.of("success", true, "message", "Swap request rejected");
    }

    /* ================= CANCEL SWAP ================= */

    @Transactional
    public Map<String, Object> cancelSwap(Long swapId, Long userId) {

        SeatSwapRequest req = swapRepo.findById(swapId)
                .orElseThrow();

        if (!req.getRequesterUserId().equals(userId)) {
            return Map.of("success", false, "message", "Unauthorized");
        }

        if (req.getStatus() != SeatSwapStatus.PENDING) {
            return Map.of("success", false, "message", "Cannot cancel processed request");
        }

        req.setStatus(SeatSwapStatus.CANCELLED);
        req.setRespondedAt(LocalDateTime.now());
        swapRepo.save(req);

        return Map.of("success", true, "message", "Swap request cancelled");
    }

    /* ================= VIEW REQUESTS ================= */

    public List<SeatSwapRequest> incoming(Long userId) {
        return swapRepo.findByTargetUserId(userId);
    }

    public List<SeatSwapRequest> outgoing(Long userId) {
        return swapRepo.findByRequesterUserId(userId);
    }
}
