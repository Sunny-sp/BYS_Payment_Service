package com.bookyourshow.paymentservice.payment.service;

import com.bookyourshow.paymentservice.booking.client.BookingClient;
import com.bookyourshow.paymentservice.booking.dto.response.BookingResponse;
import com.bookyourshow.paymentservice.payment.dto.request.CreatePaymentRequest;
import com.bookyourshow.paymentservice.payment.dto.response.PaymentResponse;
import com.bookyourshow.paymentservice.payment.event.PaymentSuccessfulEvent;
import com.bookyourshow.paymentservice.payment.model.Payment;
import com.bookyourshow.paymentservice.payment.model.PaymentStatus;
import com.bookyourshow.paymentservice.payment.producer.PaymentEventProducer;
import com.bookyourshow.paymentservice.payment.repository.PaymentRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingClient bookingClient;

    private final PaymentEventProducer paymentEventProducer;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingClient bookingClient,
            PaymentEventProducer paymentEventProducer
    ) {
        this.paymentRepository = paymentRepository;
        this.bookingClient = bookingClient;
        this.paymentEventProducer = paymentEventProducer;
    }

    @Transactional
    public PaymentResponse createPayment(
            CreatePaymentRequest request,
            Long userId
    ) {

        // 1. Get booking from booking-service
        BookingResponse booking;

        try {
            booking = bookingClient.getBookingById(
                    request.bookingId()
            );
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Booking not found"
            );
        }

        // 2. Make sure booking belongs to authenticated user
        if (!booking.userId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot pay for this booking"
            );
        }

        // 3. Prevent duplicate successful payment
        if (paymentRepository.existsByBookingIdAndStatus(
                booking.id(),
                PaymentStatus.SUCCESS
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is already paid"
            );
        }

        // 4. Create payment
        Payment payment = new Payment();

        payment.setBookingId(booking.id());
        payment.setUserId(booking.userId());
        payment.setAmount(booking.totalAmount());
        payment.setStatus(PaymentStatus.PENDING);

        payment = paymentRepository.save(payment);

        // 5. Simulate payment processing
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId(
                "TXN-" + UUID.randomUUID()
        );

        payment = paymentRepository.save(payment);

        PaymentSuccessfulEvent event =
                new PaymentSuccessfulEvent(
                        payment.getId(),
                        payment.getBookingId(),
                        payment.getUserId(),
                        payment.getAmount(),
                        payment.getTransactionId(),
                        Instant.now()
                );
        paymentEventProducer.publishPaymentSuccessful(event);
        return toPaymentResponse(payment);
    }

    private PaymentResponse toPaymentResponse(
            Payment payment
    ) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getCreatedAt()
        );
    }
}