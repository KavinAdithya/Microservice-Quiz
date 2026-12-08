package com.techcrack.quizAuthService.service;

import com.techcrack.quizAuthService.exception.JwtTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.security.WeakKeyException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {
    private final JWTConfiguration configuration;

    public JwtService(JWTConfiguration configuration) {
        this.configuration = configuration;
    }

    public String generateToken(String username, List<String> roles) {
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + configuration.getExpiration()))
                .signWith(getKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private <T>T extractClaim(String token, Function<Claims, T> claimExtract) {
        final Claims claims = extractAllClaims(token);
        return claimExtract.apply(claims);
    }

    public Date extractExpiredDate(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (SignatureException e) {
            throw new JwtTokenException("Invalid Signature key to parse the token");
        }
    }

    private SecretKey getKey() {
        try {
            return Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(configuration.getSecret())
            );
        } catch (WeakKeyException e) {
            throw new JwtTokenException("Weak key : " + e.getMessage());
        }

    }

    public boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (ExpiredJwtException e) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        return extractExpiredDate(token).before(new Date());
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public List<SimpleGrantedAuthority> extractRoles(String token) {
        List<?> claims = extractAllClaims(token).get("roles", List.class);

        return claims.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(SimpleGrantedAuthority::new)
                .toList();
    }
}
