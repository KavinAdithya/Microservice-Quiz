package com.techcrack.quizAuthService.service;

import com.techcrack.quizAuthService.entity.CustomUserDetail;
import com.techcrack.quizAuthService.entity.User;
import com.techcrack.quizAuthService.repository.UserRepository;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerUserDetailServiceTest {
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private CustomerUserDetailService customerUserDetailService;

    @Test
    public void loadUserByUsername_Test() {
        when(userRepository.findByUsername(any()))
                .thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () -> customerUserDetailService.loadUserByUsername("kakak"));
    }
}