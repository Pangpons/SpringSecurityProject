package com.pangpons.springsecurityproject.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Service
public class JwtService {

    private static final long MILLIS = TimeUnit.MINUTES.toMillis(30);
    private static final String SECRET_KEY = "239B0133EEF4C958D33C961C5FB91D3DE5C99B863A23CDF2D689739429B1BA3E";

    public String getToken(@NonNull Authentication authentication) {
        return Jwts.builder()
                .subject(authentication.getName())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusMillis(MILLIS)))
                .signWith(signInKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, String username) {
        final String extractUsername = extractUsername(token);
        return extractUsername.equals(username) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, claims -> claims.getExpiration().before(new Date()));
    }

    private <T> T extractClaim(String token, @NonNull Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) signInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private @NonNull Key signInKey() {
        final byte[] decodeKey = Base64.getDecoder().decode(SECRET_KEY);

        return Keys.hmacShaKeyFor(decodeKey);
    }
}
