package com.techcrack.quizAuthService.service;

import com.techcrack.quizAuthService.dto.*;
import com.techcrack.quizAuthService.entity.CustomUserDetail;
import com.techcrack.quizAuthService.entity.User;
import com.techcrack.quizAuthService.exception.DependencyMissedException;
import com.techcrack.quizAuthService.exception.UnAuthenticatedException;
import com.techcrack.quizAuthService.exception.UserDetailException;
import com.techcrack.quizAuthService.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserService(UserRepository repository, PasswordEncoder encoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.repository = repository;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public void createUser(UserDto userDto) {
        if (validateUserRegisterData(userDto))
            throw new UserDetailException("Invalid user details to register new user. Please check the data.");

        if (encoder == null)
            throw new DependencyMissedException("Password encoder failed to auto wire.");

        User user = new User();
        user.setName(userDto.name());
        user.setUsername(userDto.username());
        user.setPassword(encoder.encode(userDto.password()));
        user.setEmail(userDto.email());

        repository.save(user);
    }

    private boolean validateUserRegisterData(UserDto userDto) {
        return userDto == null ||
                userDto.email() == null ||
                !userDto.email().contains("@") ||
                userDto.name() == null ||
                userDto.name().isBlank() ||
                userDto.username() == null ||
                userDto.username().isBlank() ||
                userDto.password() == null ||
                userDto.password().isBlank();
    }

    public Optional<User> getAuthenticationDetails(String username) {
        return repository.findByUsername(username);
    }

    public AuthenticatedResponse authenticateUser(AuthenticationRequest request) {
        if (validateLoginCredential(request))
            throw new UnAuthenticatedException("Invalid user credential");

        Authentication authentication = null;

        try {
             authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new UnAuthenticatedException("Invalid username or password");
        }

        String token = jwtService.generateToken(request.username(), List.of("USER"));

        return new AuthenticatedResponse(authentication.getName(), token);
    }

    private boolean validateLoginCredential(AuthenticationRequest request) {
        return request == null ||
                request.username() == null ||
                request.username().isBlank() ||
                request.password() == null ||
                request.password().isBlank();
    }

    public LoggedInUserDetail getCurrentUser() {
        CustomUserDetail userDetails = (CustomUserDetail) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (userDetails == null)
            throw new UnAuthenticatedException("Failed to extract user details");

        User user = userDetails.getUser();

        if (user == null)
            throw new UserDetailException("Failed to extract user details.");

        return new LoggedInUserDetail(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail()
        );
    }
}
