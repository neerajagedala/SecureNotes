package com.notesapp.secure_notes_app.serviceimpl;

import com.notesapp.secure_notes_app.dto.UserRegisterDTO;
import com.notesapp.secure_notes_app.dto.UserResponseDTO;
import com.notesapp.secure_notes_app.entity.Role;
import com.notesapp.secure_notes_app.entity.User;
import com.notesapp.secure_notes_app.exception.ResourceNotFoundException;
import com.notesapp.secure_notes_app.exception.DuplicateResourceException;
import com.notesapp.secure_notes_app.repository.UserRepository;
import com.notesapp.secure_notes_app.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDTO registerUser(UserRegisterDTO userRegisterDTO) {

        if (userRepository.existsByUsername(userRegisterDTO.getUsername())) {
            throw new DuplicateResourceException("Username already taken: " + userRegisterDTO.getUsername());
        }

        if (userRepository.existsByEmail(userRegisterDTO.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + userRegisterDTO.getEmail());
        }

        User user = new User();
        user.setUsername(userRegisterDTO.getUsername());
        user.setEmail(userRegisterDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userRegisterDTO.getPassword()));
        user.setRole(Role.USER);

        User savedUser = userRepository.save(user);

        return mapToResponseDTO(savedUser);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToResponseDTO(user);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }

    private UserResponseDTO mapToResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}