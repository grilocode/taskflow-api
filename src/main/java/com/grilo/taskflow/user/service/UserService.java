package com.grilo.taskflow.user.service;

import com.grilo.taskflow.exception.EmailAlreadyExistsException;
import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.user.dtos.UserRequestDto;
import com.grilo.taskflow.user.dtos.UserResponseDto;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Optional<UserResponseDto> getUserById(Long id) {
        return userRepository.findById(id)
                .map(UserResponseDto::new);
    }

    @Transactional
    public UserResponseDto saveUser(UserRequestDto userRequestDto) {

        if (userRepository.existsByEmail(userRequestDto.email())) {
            throw new EmailAlreadyExistsException("Email already exists.");
        }

        User userSaved = new User();
        userSaved.setName(userRequestDto.name());
        userSaved.setEmail(userRequestDto.email());
        userSaved.setPassword(userRequestDto.password());

        return new UserResponseDto(userRepository.save(userSaved));
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto userRequestDto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!user.getEmail().equals(userRequestDto.email())
                && userRepository.existsByEmail(userRequestDto.email())) {

            throw new EmailAlreadyExistsException("Email already exists.");
        }

        user.setName(userRequestDto.name());
        user.setEmail(userRequestDto.email());
        user.setPassword(userRequestDto.password());

        return new UserResponseDto(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found.");
        }

        userRepository.deleteById(id);
    }
}