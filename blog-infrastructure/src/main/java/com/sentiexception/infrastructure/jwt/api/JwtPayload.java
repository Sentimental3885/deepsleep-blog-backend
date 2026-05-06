package com.sentiexception.infrastructure.jwt.api;

import io.jsonwebtoken.Claims;

import static com.sentiexception.infrastructure.jwt.api.JwtClaimNames.ROLE_CLAIM_KEY;
import static com.sentiexception.infrastructure.jwt.api.JwtClaimNames.TOKEN_VERSION_CLAIM_KEY;

public record JwtPayload(
        Long userId,
        Integer role,
        Integer tokenVersion
) {

    public static JwtPayload fromClaims(Claims claims) {
        return new JwtPayload(
                Long.valueOf(claims.getSubject()),
                claims.get(ROLE_CLAIM_KEY, Integer.class),
                claims.get(TOKEN_VERSION_CLAIM_KEY, Integer.class)
        );
    }
}
