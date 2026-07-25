package com.example.demo.service;

import com.example.demo.dto.user.*;
import com.example.demo.jwt.JwtUtil;
import com.example.demo.entity.RefreshToken;
import com.example.demo.jwt.RefreshTokenService;
import com.example.demo.jwt.TokenBlacklistService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final TokenBlacklistService tokenBlacklistService;

    public UserResponseDTO register(UserRegisterRequestDTO request){

        if(repository.existsByUsername(request.getUsername())){
            throw new RuntimeException("Username already exists");
        }
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();
        repository.save(user);

        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }

    public String generateToken(String username){
        User user = repository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return jwtUtil.generateAccessToken(user);
    }

    public TokenResponseDTO login(LoginRequestDTO request){

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()));

        User user = repository.findByUsername(request.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtUtil.generateAccessToken(user);

        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(user.getId());

        return new TokenResponseDTO(
                accessToken,
                refreshToken.getToken(),
                "Bearer");
    }

    public TokenResponseDTO refresh(RefreshTokenRequestDTO request) {
        return refreshTokenService.refreshToken(request.getRefreshToken());
    }

    public void logout(String token) {
        Claims claims = jwtUtil.extractAllClaims(token);

        Date expiration = claims.getExpiration();
        long ttlMillis = expiration.getTime() - System.currentTimeMillis();
        long ttlSeconds = ttlMillis / 1000;

        tokenBlacklistService.blacklistToken(token, ttlSeconds);
    }
}