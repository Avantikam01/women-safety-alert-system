package com.womensafety.service;

import com.womensafety.dto.AdminLoginRequest;
import com.womensafety.dto.AuthResponse;
import com.womensafety.exception.ApiException;
import com.womensafety.exception.ResourceNotFoundException;
import com.womensafety.model.Admin;
import com.womensafety.model.User;
import com.womensafety.repository.AdminRepository;
import com.womensafety.repository.UserRepository;
import com.womensafety.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AdminService(AdminRepository adminRepository, UserRepository userRepository,
                         PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse login(AdminLoginRequest request) {
        Admin admin = adminRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ApiException("Invalid admin credentials", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new ApiException("Invalid admin credentials", HttpStatus.UNAUTHORIZED);
        }

        String token = jwtUtil.generateToken(admin.getUsername(), admin.getId(), "ADMIN");
        return new AuthResponse(token, admin.getId(), admin.getUsername(), admin.getUsername(), "ADMIN");
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> searchUsers(String keyword) {
        return userRepository.searchUsers(keyword);
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }
}
