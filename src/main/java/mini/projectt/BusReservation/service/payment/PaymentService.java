package mini.projectt.BusReservation.service.payment;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

import mini.projectt.BusReservation.enums.PaymentStatus;
import mini.projectt.BusReservation.model.payment.Payment;
import mini.projectt.BusReservation.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Create mock payment
    public Payment initiatePayment(Double amount) {

        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setCreatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    // Mark payment success
    public Payment markSuccess(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow();

        payment.setStatus(PaymentStatus.SUCCESS);
        return paymentRepository.save(payment);
    }

    // Mark payment failure
    public Payment markFailure(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow();

        payment.setStatus(PaymentStatus.FAILED);
        return paymentRepository.save(payment);
    }
}
