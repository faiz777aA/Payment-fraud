package com.example.payments.payment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class PaymentServiceTest {
    @Autowired
    private PaymentService service;

    @Test
    void createsCapturesAndRefundsPayment() {
        Payment payment = service.create(
                new CreatePaymentRequest(new BigDecimal("100.00"), "usd", "order-123"),
                "idem-123");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);

        payment = service.capture(payment.getId());
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CAPTURED);
        assertThat(payment.getCapturedAmount()).isEqualByComparingTo("100.00");

        payment = service.refund(payment.getId(), new BigDecimal("40.00"));
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUND_PARTIAL);
        assertThat(payment.getRefundedAmount()).isEqualByComparingTo("40.00");
    }

    @Test
    void rejectsRefundAboveCapturedAmount() {
        Payment payment = service.create(
                new CreatePaymentRequest(new BigDecimal("25.00"), "USD", "order-456"),
                "idem-456");
        payment = service.capture(payment.getId());

        assertThatThrownBy(() -> service.refund(payment.getId(), new BigDecimal("30.00")))
                .isInstanceOf(PaymentException.class);
    }
}
