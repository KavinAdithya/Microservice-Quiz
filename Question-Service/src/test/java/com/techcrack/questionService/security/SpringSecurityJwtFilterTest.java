package com.techcrack.questionService.security;

import com.techcrack.questionService.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class SpringSecurityJwtFilterTest {
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private SpringSecurityJwtFilter jwtFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_validToken_authenticateUser() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer valid-token");

        List<SimpleGrantedAuthority> roles = List.of(
                new SimpleGrantedAuthority("USER"),
                new SimpleGrantedAuthority("ADMIN")
        );

        when(jwtService.validateToken("valid-token")).thenReturn(true);
        when(jwtService.extractUsername("valid-token")).thenReturn("kavin");
        when(jwtService.extractRoles("valid-token")).thenReturn(roles);

        jwtFilter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals("kavin", authentication.getPrincipal());
        assertEquals(roles, authentication.getAuthorities());
        assertTrue(authentication.isAuthenticated());
    }

    @Test
    void doFilter_noAuthorizationHeader_shouldNotAuthenticate() throws ServletException, IOException {
        jwtFilter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNull(authentication);
        verifyNoInteractions(jwtService);
    }

    @Test
    void doFilter_invalidAuthorizationHeader_shouldNotAuthenticate() throws ServletException, IOException {
        request.addHeader("Authorization", "Bear valid-token");

        jwtFilter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNull(authentication);
        verifyNoInteractions(jwtService);
    }

    @Test
    void doFilter_expiredToken_shouldNotAuthenticate() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer valid-token");

        when(jwtService.validateToken("valid-token")).thenReturn(false);

        jwtFilter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNull(authentication);
        verify(jwtService, never()).extractUsername(anyString());
        verify(jwtService, never()).extractRoles(anyString());
    }



    @Test
    void doFilter_extractUser_failedToParseException() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer valid-token");

        when(jwtService.validateToken("valid-token")).thenReturn(true);
        when(jwtService.extractUsername("valid-token")).thenThrow(new JwtException("No parsing the user"));

        jwtFilter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNull(authentication);
        verify(jwtService, never()).extractRoles(anyString());
    }
}