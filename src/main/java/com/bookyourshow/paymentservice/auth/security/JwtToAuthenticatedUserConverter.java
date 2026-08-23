package com.bookyourshow.paymentservice.auth.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JwtToAuthenticatedUserConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        Long userId = jwt.getClaim("userId");
        String email = jwt.getSubject();
        String role = jwt.getClaimAsString("role");

        AuthenticatedUser user =
                new AuthenticatedUser(
                        userId,
                        email
                );

        return new JwtAuthenticationToken(
                jwt,
                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + role
                        )
                ),
                email
        ) {
            @Override
            public Object getPrincipal() {
                return user;
            }
        };
    }
}