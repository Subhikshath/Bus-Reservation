package mini.projectt.BusReservation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import mini.projectt.BusReservation.model.payment.Payment;
import mini.projectt.BusReservation.service.payment.MockPaymentService;
import mini.projectt.BusReservation.service.SeatService;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final MockPaymentService paymentService;
    private final SeatService seatService;

    public PaymentController(
            MockPaymentService paymentService,
            SeatService seatService
    ) {
        this.paymentService = paymentService;
        this.seatService = seatService;
    }

    // 1️⃣ INITIATE PAYMENT
    @PostMapping("/initiate")
    public ResponseEntity<?> initiate(@RequestBody Map<String, Object> req) {

        Long userId = ((Number) req.get("userId")).longValue();
        Long tripId = ((Number) req.get("tripId")).longValue();
        Double amount = ((Number) req.get("amount")).doubleValue();

        Payment payment =
                paymentService.initiatePayment(userId, tripId, amount);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "paymentId", payment.getId(),
                "transactionId", payment.getTransactionId(),
                "status", payment.getStatus()
        ));
    }

    // 2️⃣ CONFIRM PAYMENT
    @PostMapping("/confirm")
    public ResponseEntity<?> confirm(@RequestBody Map<String, Object> req) {

        Long paymentId = ((Number) req.get("paymentId")).longValue();
        boolean success = Boolean.parseBoolean(req.get("success").toString());

        Payment payment =
                paymentService.confirmPayment(paymentId, success);

        if (payment.getStatus().name().equals("FAILED")) {
            return ResponseEntity.ok(Map.of(
                    "success", false,
                    "message", "Payment failed. Release seats."
            ));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Payment successful. Proceed to booking."
        ));
    }
}
