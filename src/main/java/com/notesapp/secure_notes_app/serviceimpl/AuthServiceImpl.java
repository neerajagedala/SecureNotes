package com.notesapp.secure_notes_app.serviceimpl;

import com.notesapp.secure_notes_app.config.JwtUtil;
import com.notesapp.secure_notes_app.config.UserPrincipal;
import com.notesapp.secure_notes_app.dto.LoginRequestDTO;
import com.notesapp.secure_notes_app.dto.LoginResponseDTO;
import com.notesapp.secure_notes_app.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {

        // NEW: delegates credential verification to Spring Security's
        // AuthenticationManager, which internally uses our CustomUserDetailsService
        // and PasswordEncoder to check the username/password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDTO.getUsername(),
                        loginRequestDTO.getPassword()
                )
        );

        // NEW: if authentication succeeded, the returned Authentication object
        // holds our UserPrincipal, from which we extract the real user data
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        String role = userPrincipal.getUser().getRole().name();
        String token = jwtUtil.generateToken(userPrincipal.getUsername(), role);

        return new LoginResponseDTO(token, userPrincipal.getUsername(), role);
    }
}