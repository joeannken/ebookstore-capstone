package com.ebookstore.service;

import com.ebookstore.config.JwtUtils;
import com.ebookstore.dto.AuthDTOs.*;
import com.ebookstore.entity.GiftPoints;
import com.ebookstore.entity.User;
import com.ebookstore.exception.BadRequestException;
import com.ebookstore.exception.UnauthorizedException;
import com.ebookstore.repository.GiftPointsRepository;
import com.ebookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final GiftPointsRepository giftPointsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered: " + req.getEmail());
        }

        User user = User.builder()
                .email(req.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName().trim())
                .phone(req.getPhone())
                .role("CUSTOMER")
                .build();

        user = userRepository.save(user);

        // Initialize welcome gift points bonus of 200 points ($20 value)
        GiftPoints giftPoints = GiftPoints.builder()
                .user(user)
                .balance(200)
                .build();
        giftPointsRepository.save(giftPoints);

        String token = jwtUtils.generateToken(user.getId(), user.getEmail(), user.getRole());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .giftPointsBalance(200)
                .build();
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        int points = giftPointsRepository.findByUserId(user.getId())
                .map(GiftPoints::getBalance)
                .orElse(0);

        String token = jwtUtils.generateToken(user.getId(), user.getEmail(), user.getRole());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .giftPointsBalance(points)
                .build();
    }
}
