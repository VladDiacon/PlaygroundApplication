package com.PrepareTest.playground.controller;

import com.PrepareTest.playground.dto.ChangePasswordRequest;
import com.PrepareTest.playground.dto.RegisterUserRequest;
import com.PrepareTest.playground.dto.UpdateUserRequest;
import com.PrepareTest.playground.dto.UserDto;
import com.PrepareTest.playground.entity.Role;
import com.PrepareTest.playground.entity.User;
import com.PrepareTest.playground.mapper.UserMapper;
import com.PrepareTest.playground.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserController target;

    @Test
    void getUser_whenUserExists_thenReturnUser() {
        var userId = 1L;
        var user = createUser(userId);
        var userDto = createUserDto(userId);

        when(userRepository.findById(any())).thenReturn(Optional.of(user));
        when(userMapper.toDto(any())).thenReturn(userDto);

        var result = target.getUser(userId);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(userDto);
    }

    private User createUser(Long id) {
        var user = new User();
        user.setId(id);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("password");
        return user;
    }

    private UserDto createUserDto(Long id) {
        var dto = new UserDto();
        dto.setId(id);
        dto.setName("Test User");
        dto.setEmail("test@example.com");
        return dto;
    }

    @Test
    void getUser_whenUserNotFound_thenReturnNotFound() {
        var userId = 1L;

        when(userRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.getUser(userId);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody()).isNull();
    }

    @Test
    void registerUser_whenValidRequest_thenReturnCreatedUser() {
        var request = createRegisterRequest();
        var user = createUser(null);
        var savedUser = createUser(1L);
        var userDto = createUserDto(1L);
        var uriBuilder = UriComponentsBuilder.newInstance();

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userMapper.toEntity(any())).thenReturn(user);
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(savedUser);
        when(userMapper.toDto(any())).thenReturn(userDto);

        var result = target.registerUser(request, uriBuilder);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isEqualTo(userDto);
        assertThat(user.getPassword()).isEqualTo("encoded");
        assertThat(user.getRole()).isEqualTo(Role.USER);
    }

    private RegisterUserRequest createRegisterRequest() {
        var request = new RegisterUserRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("password");
        return request;
    }

    @Test
    void registerUser_whenEmailExists_thenReturnBadRequest() {
        var request = createRegisterRequest();

        when(userRepository.existsByEmail(any())).thenReturn(true);

        var result = target.registerUser(request, UriComponentsBuilder.newInstance());

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody()).isEqualTo(Map.of("email", "Email is already registered."));
        verify(userRepository, never()).save(any());
    }

    @Test
    void findAllUsers_whenValidSortBy_thenReturnSortedUsers() {
        var users = List.of(createUser(1L), createUser(2L));
        var userDtos = List.of(createUserDto(1L), createUserDto(2L));

        when(userRepository.findAll(any(Sort.class))).thenReturn(users);
        when(userMapper.toDto(any())).thenReturn(userDtos.get(0), userDtos.get(1));

        var result = target.findAllUsers("token", "email");

        assertThat(result).containsExactlyElementsOf(userDtos);
    }

    @Test
    void findAllUsers_whenInvalidSortBy_thenDefaultToName() {
        var users = List.of(createUser(1L));
        var userDtos = List.of(createUserDto(1L));

        when(userRepository.findAll(any(Sort.class))).thenReturn(users);
        when(userMapper.toDto(any())).thenReturn(userDtos.get(0));

        var result = target.findAllUsers("token", "invalid");

        assertThat(result).containsExactlyElementsOf(userDtos);
    }

    @Test
    void updateUser_whenUserExists_thenReturnUpdatedUser() {
        var userId = 1L;
        var request = createUpdateRequest();
        var user = createUser(userId);
        var userDto = createUserDto(userId);

        when(userRepository.findById(any())).thenReturn(Optional.of(user));
        when(userMapper.toDto(any())).thenReturn(userDto);

        var result = target.updateUser(userId, request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isEqualTo(userDto);
        verify(userMapper).update(any(), any());
        verify(userRepository).save(any());
    }

    private UpdateUserRequest createUpdateRequest() {
        var request = new UpdateUserRequest();
        request.setName("Updated User");
        return request;
    }

    @Test
    void updateUser_whenUserNotFound_thenReturnNotFound() {
        var userId = 1L;
        var request = createUpdateRequest();

        when(userRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.updateUser(userId, request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_whenUserExists_thenReturnNoContent() {
        var userId = 1L;
        var user = createUser(userId);

        when(userRepository.findById(any())).thenReturn(Optional.of(user));

        var result = target.deleteUser(userId);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(userRepository).delete(any());
    }

    @Test
    void deleteUser_whenUserNotFound_thenReturnNotFound() {
        var userId = 1L;

        when(userRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.deleteUser(userId);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userRepository, never()).delete(any());
    }

    @Test
    void changePassword_whenValidRequest_thenReturnNoContent() {
        var userId = 1L;
        var request = new ChangePasswordRequest();
        request.setNewPassword("newPass");
        request.setOldPassword("oldPass");

        var user = createUser(userId);
        user.setPassword("oldPass");

        when(userRepository.findById(any())).thenReturn(Optional.of(user));

        var result = target.changePassword(userId, request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(user.getPassword()).isEqualTo("newPass");
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_whenUserNotFound_thenReturnNotFound() {
        var userId = 1L;
        var request = new ChangePasswordRequest();
        request.setNewPassword("newPass");
        request.setOldPassword("oldPass");

        when(userRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.changePassword(userId, request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_whenWrongOldPassword_thenReturnUnauthorized() {
        var userId = 1L;
        var request = new ChangePasswordRequest();
        request.setNewPassword("newPass");
        request.setOldPassword("wrongPass");

        var user = createUser(userId);
        user.setPassword("correctPass");

        when(userRepository.findById(any())).thenReturn(Optional.of(user));

        var result = target.changePassword(userId, request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        verify(userRepository, never()).save(any());
    }
}