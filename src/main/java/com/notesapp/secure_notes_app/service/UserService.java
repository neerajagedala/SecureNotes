package com.notesapp.secure_notes_app.service;

import com.notesapp.secure_notes_app.dto.UserRegisterDTO;
import com.notesapp.secure_notes_app.dto.UserResponseDTO;

import java.util.List;

public interface UserService {

    UserResponseDTO registerUser(UserRegisterDTO userRegisterDTO);

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(Long id);

    void deleteUser(Long id);
}