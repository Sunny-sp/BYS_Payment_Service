package com.bookyourshow.paymentservice.auth.security;

public record AuthenticatedUser(
        Long userId,
        String email
) {
}