package com.bookyourshow.paymentservice.payment.dto.response;

import com.bookyourshow.paymentservice.payment.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(

        Long id,

        Long bookingId,

        Long userId,

        BigDecimal amount,

        PaymentStatus status,

        String transactionId,

        Instant createdAt

) {
}