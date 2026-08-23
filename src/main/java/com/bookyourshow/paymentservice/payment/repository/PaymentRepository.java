package com.bookyourshow.paymentservice.payment.repository;

import com.bookyourshow.paymentservice.payment.model.Payment;
import com.bookyourshow.paymentservice.payment.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByTransactionId(String transactionId);

    boolean existsByBookingIdAndStatus(
            Long bookingId,
            PaymentStatus status
    );
}