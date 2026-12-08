package com.techcrack.quizAuthService.service;

import com.techcrack.quizAuthService.dto.AuthenticationRequest;
import com.techcrack.quizAuthService.dto.LoggedInUserDetail;
import com.techcrack.quizAuthService.dto.UserDto;
import com.techcrack.quizAuthService.entity.CustomUserDetail;
import com.techcrack.quizAuthService.entity.User;
import com.techcrack.quizAuthService.exception.UnAuthenticatedException;
import com.techcrack.quizAuthService.exception.UserDetailException;
import com.techcrack.quizAuthService.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository repository;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @Test
    public void createUser_invalidRequestData_email() {
        UserDto userDto = new UserDto(null, null, null, null);

        assertThrows(UserDetailException.class, () -> userService.createUser(userDto));

        verifyNoInteractions(repository);
        verifyNoInteractions(encoder);
        verifyNoInteractions(authenticationManager);
        verifyNoInteractions(jwtService);
    }

    @Test
    public void createUser_invalidRequestData_name() {
        UserDto userDto = new UserDto("", "", "", "demo@gmail.com");

        assertThrows(UserDetailException.class, () -> userService.createUser(userDto));

        verifyNoInteractions(repository);
        verifyNoInteractions(encoder);
        verifyNoInteractions(authenticationManager);
        verifyNoInteractions(jwtService);
    }

    @Test
    public void createUser_invalidRequestData_username() {
        UserDto userDto = new UserDto("Test", "", "", "demo@gmail.com");

        assertThrows(UserDetailException.class, () -> userService.createUser(userDto));

        verifyNoInteractions(repository);
        verifyNoInteractions(encoder);
        verifyNoInteractions(authenticationManager);
        verifyNoInteractions(jwtService);
    }

    @Test
    public void createUser_invalidRequestData_password() {
        UserDto userDto = new UserDto("Test", "Test", "", "demo@gmail.com");

        assertThrows(UserDetailException.class, () -> userService.createUser(userDto));

        verifyNoInteractions(repository);
        verifyNoInteractions(encoder);
        verifyNoInteractions(authenticationManager);
        verifyNoInteractions(jwtService);
    }

    @Test
    public void authenticateUser_invalidInputCredential() {
        AuthenticationRequest authenticationRequest = new AuthenticationRequest("   ",  "Test@123");

        assertThrows(UnAuthenticatedException.class, () -> userService.authenticateUser(authenticationRequest));

        verifyNoInteractions(repository);
        verifyNoInteractions(encoder);
        verifyNoInteractions(authenticationManager);
        verifyNoInteractions(jwtService);
    }

    @Test
    public void authenticateUser_invalidCredential() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credential"));

        AuthenticationRequest authenticationRequest = new AuthenticationRequest("Test",  "Test@123");

        assertThrows(UnAuthenticatedException.class, () -> userService.authenticateUser(authenticationRequest));

        verifyNoInteractions(repository);
        verifyNoInteractions(encoder);
        verifyNoInteractions(jwtService);

    }

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUser_validUser_shouldReturnLoggedInUserDetail() {
        final CustomUserDetail customUserDetail = mock(CustomUserDetail.class);
        final User user = mock(User.class);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        customUserDetail,
                        null,
                        List.of(new SimpleGrantedAuthority("USER"))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        when(customUserDetail.getUser()).thenReturn(user);

        when(user.getId()).thenReturn(1L);
        when(user.getName()).thenReturn("Kavin");
        when(user.getUsername()).thenReturn("kavin");
        when(user.getEmail()).thenReturn("kavin@example.com");

        LoggedInUserDetail result = userService.getCurrentUser();

        assertNotNull(result);
        assertEquals(1L, result.userId());
        assertEquals("Kavin", result.name());
        assertEquals("kavin", result.username());
        assertEquals("kavin@example.com", result.email());
    }

    @Test
    public void getCurrentUser_noLoginException() {
        final CustomUserDetail customUserDetail = mock(CustomUserDetail.class);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        customUserDetail,
                        null,
                        List.of(new SimpleGrantedAuthority("USER"))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        assertThrows(UserDetailException.class, () -> userService.getCurrentUser());

        verifyNoInteractions(repository);
        verifyNoInteractions(encoder);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(authenticationManager);
    }
}