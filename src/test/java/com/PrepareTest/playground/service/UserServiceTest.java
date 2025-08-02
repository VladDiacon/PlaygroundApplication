package com.PrepareTest.playground.service;

import com.PrepareTest.playground.entity.User;
import com.PrepareTest.playground.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService target;

    @Test
    void loadUserByUsername_whenUserExists_thenReturnUserDetails() {
        var email = "test@example.com";
        var password = "encodedPassword";
        var user = User.builder()
                .email(email)
                .password(password)
                .build();
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        var result = target.loadUserByUsername(email);

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(email);
        assertThat(result.getPassword()).isEqualTo(password);
        assertThat(result.getAuthorities()).isEmpty();
    }

    @Test
    void loadUserByUsername_whenUserNotFound_thenThrowUsernameNotFoundException() {
        var email = "nonexistent@example.com";
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> target.loadUserByUsername(email))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }
}