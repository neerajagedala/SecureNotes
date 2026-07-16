package com.notesapp.secure_notes_app.serviceimpl;

import com.notesapp.secure_notes_app.config.UserPrincipal;
import com.notesapp.secure_notes_app.entity.User;
import com.notesapp.secure_notes_app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // NEW: wraps our User entity in the UserPrincipal adapter
        // so Spring Security can work with it
        return new UserPrincipal(user);
    }
}