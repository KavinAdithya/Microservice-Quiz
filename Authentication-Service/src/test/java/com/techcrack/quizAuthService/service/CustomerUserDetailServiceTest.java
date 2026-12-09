package com.techcrack.quizAuthService.service;

import com.techcrack.quizAuthService.entity.CustomUserDetail;
import com.techcrack.quizAuthService.entity.User;
import com.techcrack.quizAuthService.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerUserDetailServiceTest {
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private CustomerUserDetailService customerUserDetailService;

    @Test
    public void loadUserByUsername_Test() {
        when(userRepository.findByUsername("kakak"))
                .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> customerUserDetailService.loadUserByUsername("kakak"));
    }

    @Test
    void loadUserByUsername_userExists_shouldReturnUserDetails() {

        User user = new User();

        user.setId(1L);
        user.setEmail("test@gmail.com");
        user.setName("test");
        user.setUsername("test123");
        user.setPassword("Test@123");

        when(userRepository.findByUsername("kavin"))
                .thenReturn(Optional.of(user));

        UserDetails result =
                customerUserDetailService.loadUserByUsername("kavin");

        assertEquals(result.getUsername(), user.getUsername());
        assertEquals(result.getPassword(), user.getPassword());
        assertNotNull(result);
        assertInstanceOf(CustomUserDetail.class, result);
    }
}