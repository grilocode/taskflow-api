package com.grilo.taskflow.user.service;

import com.grilo.taskflow.exception.EmailAlreadyExistsException;
import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.user.dtos.UserRequestDto;
import com.grilo.taskflow.user.dtos.UserResponseDto;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldFindUserById() {

        User user = new User();
        user.setId(1L);
        user.setName("Miguel");
        user.setEmail("miguel@gmail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<UserResponseDto> result = userService.getUserById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("Miguel", result.get().name());
        assertEquals("miguel@gmail.com", result.get().email());

        verify(userRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenUserDoesNotExist() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<UserResponseDto> result = userService.getUserById(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldSaveUserSuccessfully() {

        UserRequestDto userRequestDto =
                new UserRequestDto("Miguel", "miguel@gmail.com", "123456");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Miguel");
        savedUser.setEmail("miguel@gmail.com");

        when(userRepository.existsByEmail(userRequestDto.email())).thenReturn(false);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponseDto result = userService.saveUser(userRequestDto);

        assertEquals(1L, result.id());
        assertEquals("Miguel", result.name());
        assertEquals("miguel@gmail.com", result.email());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        UserRequestDto userRequestDto =
                new UserRequestDto("Miguel", "miguel@gmail.com", "123456");

        when(userRepository.existsByEmail(userRequestDto.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> userService.saveUser(userRequestDto));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldUpdateUserSuccessfully() {

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Miguel");
        savedUser.setEmail("miguel@gmail.com");

        UserRequestDto userRequestDto =
                new UserRequestDto("Miguel Grilo", "miguelgrilo@gmail.com", "654321");

        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));

        when(userRepository.existsByEmail(userRequestDto.email())).thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto result = userService.updateUser(1L, userRequestDto);

        assertEquals(1L, result.id());
        assertEquals("Miguel Grilo", result.name());
        assertEquals("miguelgrilo@gmail.com", result.email());
        assertEquals("654321", savedUser.getPassword());
    }

    @Test
    void shouldUpdateUserKeepingSameEmail() {

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Miguel");
        savedUser.setEmail("miguel@gmail.com");

        UserRequestDto userRequestDto =
                new UserRequestDto("Miguel Grilo", "miguel@gmail.com", "123456");

        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto result = userService.updateUser(1L, userRequestDto);

        assertEquals(1L, result.id());
        assertEquals("Miguel Grilo", result.name());
        assertEquals("miguel@gmail.com", result.email());
        assertEquals("123456", savedUser.getPassword());

        verify(userRepository, never()).existsByEmail(any());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithEmailAlreadyInUse() {

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Miguel");
        savedUser.setEmail("miguel@gmail.com");

        UserRequestDto userRequestDto =
                new UserRequestDto("Miguel Grilo", "outro@gmail.com", "654321");

        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));

        when(userRepository.existsByEmail(userRequestDto.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> userService.updateUser(1L, userRequestDto));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentUser() {

        UserRequestDto userRequestDto =
                new UserRequestDto("Miguel Grilo", "miguelgrilo@gmail.com", "654321");

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.updateUser(1L, userRequestDto));
    }

    @Test
    void shouldDeleteUserSuccessfully() {

        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentUser() {

        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(1L));

        verify(userRepository, never()).deleteById(1L);
    }
}