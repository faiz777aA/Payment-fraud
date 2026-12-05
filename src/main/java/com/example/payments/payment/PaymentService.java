package com.example.payments.payment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Payment create(CreatePaymentRequest request, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            return repository.findByIdempotencyKey(idempotencyKey)
                    .orElseGet(() -> persistNew(request, idempotencyKey));
        }
        return persistNew(request, null);
    }

    private Payment persistNew(CreatePaymentRequest request, String idempotencyKey) {
        Payment payment = new Payment();
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency().toUpperCase(Locale.ROOT));
        payment.setExternalReference(request.externalReference());
        payment.setIdempotencyKey(idempotencyKey);
        return repository.save(payment);
    }

    @Transactional(readOnly = true)
    public Payment get(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new PaymentException("Payment not found"));
    }

    @Transactional
    public Payment capture(UUID id) {
        Payment payment = get(id);
        if (payment.getStatus() == PaymentStatus.REFUND_FULL
                || payment.getStatus() == PaymentStatus.FAILED) {
            throw new PaymentException("Payment cannot be captured");
        }
        payment.setCapturedAmount(payment.getAmount());
        payment.setStatus(PaymentStatus.CAPTURED);
        return repository.save(payment);
    }

    @Transactional
    public Payment refund(UUID id, BigDecimal amount) {
        Payment payment = get(id);
        if (payment.getCapturedAmount().compareTo(BigDecimal.ZERO) == 0) {
            throw new PaymentException("Payment has not been captured");
        }

        BigDecimal refundable = payment.getCapturedAmount().subtract(payment.getRefundedAmount());
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.compareTo(refundable) > 0) {
            throw new PaymentException("Refund amount exceeds the refundable balance");
        }

        payment.setRefundedAmount(payment.getRefundedAmount().add(amount));
        payment.setStatus(payment.getRefundedAmount().compareTo(payment.getCapturedAmount()) == 0
                ? PaymentStatus.REFUND_FULL
                : PaymentStatus.REFUND_PARTIAL);
        return repository.save(payment);
    }
}
