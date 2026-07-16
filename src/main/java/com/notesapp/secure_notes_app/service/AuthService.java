package com.notesapp.secure_notes_app.service;

import com.notesapp.secure_notes_app.dto.LoginRequestDTO;
import com.notesapp.secure_notes_app.dto.LoginResponseDTO;

public interface AuthService {

    LoginResponseDTO login(LoginRequestDTO loginRequestDTO);
}