package com.sentiexception.infrastructure.jwt.api;

import com.sentiexception.infrastructure.jwt.config.JwtTokenProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static com.sentiexception.infrastructure.jwt.api.JwtClaimNames.ROLE_CLAIM_KEY;
import static com.sentiexception.infrastructure.jwt.api.JwtClaimNames.TOKEN_VERSION_CLAIM_KEY;

public class JwtTokenUtils {

    private final JwtTokenProperties props;
    private final SecretKey secretKey;

    public JwtTokenUtils(JwtTokenProperties props) {
        this.props = props;
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(props.secret())
        );
    }

    private final SecureRandom secureRandom = new SecureRandom();

    private static final int DEFAULT_TOKEN_BYTES = 32;

    public String generateAccessToken(JwtPayload payload) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(payload.userId().toString())
                .claim(ROLE_CLAIM_KEY, payload.role())
                .claim(TOKEN_VERSION_CLAIM_KEY, payload.tokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(props.accessTokenExpireSeconds())))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public JwtPayload parse(String jwsToken) {
        Claims claims = Jwts.parser().verifyWith(secretKey)
                .build()
                .parseSignedClaims(jwsToken)
                .getPayload();

        return JwtPayload.fromClaims(claims);
    }

    public String generateRefreshToken() {
        return generateRefreshToken(DEFAULT_TOKEN_BYTES);
    }

    public String generateRefreshToken(int byteLength) {
        byte[] bytes = new byte[byteLength];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

}

