package com.womensafety.service;

import com.womensafety.dto.*;
import com.womensafety.exception.ApiException;
import com.womensafety.exception.ResourceNotFoundException;
import com.womensafety.model.User;
import com.womensafety.repository.AlertRepository;
import com.womensafety.repository.EmergencyContactRepository;
import com.womensafety.repository.UserRepository;
import com.womensafety.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final EmergencyContactRepository contactRepository;
    private final AlertRepository alertRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository,
                        EmergencyContactRepository contactRepository,
                        AlertRepository alertRepository,
                        PasswordEncoder passwordEncoder,
                        JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        this.alertRepository = alertRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException("Email is already registered", HttpStatus.CONFLICT);
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new ApiException("Phone number is already registered", HttpStatus.CONFLICT);
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setBloodGroup(request.getBloodGroup());

        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getEmail(), saved.getId(), "USER");

        return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), "USER");
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new ApiException("Invalid email or password", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), "USER");
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), "USER");
    }

    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int contactCount = (int) contactRepository.countByUserId(userId);
        long alertCount = alertRepository.findByUserIdOrderByTriggeredAtDesc(userId).size();

        return new UserProfileResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getPhone(),
                user.getBloodGroup(), user.getCreatedAt(), contactCount, alertCount
        );
    }
}
