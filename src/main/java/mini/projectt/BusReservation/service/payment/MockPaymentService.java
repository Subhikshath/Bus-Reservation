package mini.projectt.BusReservation.service.payment;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import mini.projectt.BusReservation.enums.PaymentStatus;
import mini.projectt.BusReservation.model.payment.Payment;
import mini.projectt.BusReservation.repository.PaymentRepository;

@Service
public class MockPaymentService {

    private final PaymentRepository paymentRepository;

    public MockPaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Step 1: create payment
    public Payment initiatePayment(Long userId, Long tripId, Double amount) {

        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setTripId(tripId);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionId(generateTransactionId());
        payment.setCreatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    // Step 2: mock confirm
    public Payment confirmPayment(Long paymentId, boolean success) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(
                success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED
        );

        return paymentRepository.save(payment);
    }


    private String generateTransactionId() {
    String date = LocalDate.now()
            .format(DateTimeFormatter.BASIC_ISO_DATE); // 20260123

    String random =
            RandomStringUtils.randomAlphanumeric(8).toUpperCase();

    return "TXN" + date + "BUS" + random;
}

}
