package com.techcrack.quizservice.jwt;

import com.techcrack.quizservice.exception.jwt.JwtTokenException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private static final String SECRET =
            "VGhpc0lzQVNlY3JldEtleUZvclRlc3RpbmdKV1QxMjM0NTY=";

    private String token;
    private final JwtService jwtService;
    private Date generatedDate;
    private final JWTConfiguration configuration;

    public JwtServiceTest() {
        configuration = new JWTConfiguration();
        configuration.setSecret(SECRET);

        jwtService = new JwtService(configuration);
    }

    @BeforeEach
    public void generateToken() {
        SecretKey key = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(SECRET)
        );

        generatedDate = new Date(System.currentTimeMillis() + 6000);
        token = Jwts
                .builder()
                .claim("roles", List.of("USER", "Admin"))
                .subject("kavin")
                .expiration(generatedDate)
                .signWith(key)
                .compact();
    }

    @Test
    public void invalidSignature_exceptionTest() {
        configuration.setSecret("VGhpc0lzQVNlY3JldEtleUZvclRlc3RpbmdKV1QxMjM0NTY9");
        assertThrows(JwtTokenException.class, () -> jwtService.extractUsername(token));
        configuration.setSecret(SECRET);
    }

    @Test
    public void invalidKey_exceptionTest() {
        configuration.setSecret("eryui");
        assertThrows(JwtTokenException.class, () -> jwtService.extractUsername(token));
        configuration.setSecret(SECRET);
    }

    @Test
    public void extractUsername_returnsCorrectUsername() {
        assertEquals("kavin", jwtService.extractUsername(token));
    }

    @Test
    public void validateToken_returnsTrueForValidToken() {
        assertTrue(jwtService.validateToken(token));
    }

    @Test
    public void validateToken_returnsFalseForExpiredToken() {
        try {
            Thread.sleep(7_000);
        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
        }

        assertFalse(jwtService.validateToken(token));
    }

    @Test
    public void extractExpiration_returnsCorrectDate() {
        assertEquals(generatedDate.getTime(), jwtService.extractExpiration(token).getTime(), 1000);
    }

    @Test
    public void extractUserRoles_returnsCorrectData() {
        assertEquals(List.of(new SimpleGrantedAuthority("USER"),
                new SimpleGrantedAuthority("Admin")), jwtService.extractRoles(token));
    }
}