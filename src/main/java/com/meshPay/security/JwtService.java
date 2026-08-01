
package com.meshPay.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${meshpay.jwt.secret}")
    private String secret;

    @Value("${meshpay.jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey getSigningKey() {
        // HMAC-SHA signing needs the secret as raw bytes, not a plain string
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Creates a signed token for the given username, valid for expirationMs.
    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    // Extracts the username from a valid token. Throws if the token is
    // invalid, expired, or the signature doesn't match -- callers should
    // only call this after confirming the token parses successfully.
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    // Returns true only if the token's signature is valid AND it hasn't expired.
    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}