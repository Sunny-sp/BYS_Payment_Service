package com.bookyourshow.paymentservice.payment.controller;

import com.bookyourshow.paymentservice.auth.security.AuthenticatedUser;
import com.bookyourshow.paymentservice.common.response.ApiResponse;
import com.bookyourshow.paymentservice.payment.dto.request.CreatePaymentRequest;
import com.bookyourshow.paymentservice.payment.dto.response.PaymentResponse;
import com.bookyourshow.paymentservice.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            Authentication authentication,
            @Valid @RequestBody CreatePaymentRequest request
    ) {

        AuthenticatedUser authenticatedUser =
                (AuthenticatedUser) authentication.getPrincipal();

        Long userId = authenticatedUser.userId();

        PaymentResponse payment =
                paymentService.createPayment(
                        request,
                        userId
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                "Payment created successfully",
                                payment
                        )
                );
    }
}