package com.msme.platform.auth;

import com.msme.platform.common.exception.BadRequestException;
import com.msme.platform.user.UserEntity;
import com.msme.platform.user.UserRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already registered");
        }

        UserEntity entity = new UserEntity();
        entity.setEmail(request.email().toLowerCase());
        entity.setPassword(passwordEncoder.encode(request.password()));
        entity.setRole(request.role());
        UserEntity saved = userRepository.save(entity);
        log.info("Registered user {} with role {}", saved.getEmail(), saved.getRole());
        return issueToken(saved);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        log.info("Successful login for {}", user.getEmail());
        return issueToken(user);
    }

    private AuthResponse issueToken(UserEntity user) {
        var userDetails = org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();

        String token = jwtService.generateToken(userDetails, Map.of("role", user.getRole().name(), "userId", user.getId()));
        return new AuthResponse(user.getId(), user.getEmail(), user.getRole(), token);
    }
}
