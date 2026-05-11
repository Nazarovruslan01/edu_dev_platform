package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.AuthRequest;
import com.alanyaholidays.edu.platform.dto.AuthResponse;
import com.alanyaholidays.edu.platform.dto.RegisterRequest;
import com.alanyaholidays.edu.platform.entity.User;
import com.alanyaholidays.edu.platform.repository.UserRepository;
import com.alanyaholidays.edu.platform.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        User user = User.builder()
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .firstName(request.firstName())
            .lastName(request.lastName())
            .role(User.Role.STUDENT)
            .build();

        try {
            userRepository.save(user);
            userRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // The DB UNIQUE constraint on users.email is the authoritative guard.
            // A pre-check (existsByEmail) would create a TOCTOU race: two concurrent
            // registrations with the same email could both pass the check before either
            // inserts. Catching the constraint violation here makes it atomic.
            throw new IllegalArgumentException("Email already registered");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return mapToAuthResponse(user, token);
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return mapToAuthResponse(user, token);
    }

    private AuthResponse mapToAuthResponse(User user, String token) {
        return new AuthResponse(
            token,
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRole().name()
        );
    }
}
