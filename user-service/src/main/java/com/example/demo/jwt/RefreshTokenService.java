package com.example.demo.jwt;

import com.example.demo.dto.user.TokenResponseDTO;
import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.User;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshExpiration;

    public RefreshToken createRefreshToken(String userId){

        User user = userRepository.findById(userId)
                .orElseThrow(()-> new RuntimeException("user not found"));

        RefreshToken token = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshExpiration))
                .build();

        return repository.save(token);
    }

    public RefreshToken verifyExpiration(RefreshToken token){

        if(token.getExpiryDate().isBefore(Instant.now())){
            repository.delete(token);
            throw new RuntimeException("Refresh Token expired");
        }

        return token;
    }

    @Transactional
    public TokenResponseDTO refreshToken(String requestToken) {
        RefreshToken refreshToken = repository.findByToken(requestToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        verifyExpiration(refreshToken);

        User user = refreshToken.getUser();

        // Rotation: xóa refresh token cũ
        repository.delete(refreshToken);

        // tạo access token mới
        String newAccessToken = jwtUtil.generateAccessToken(user);

        // tạo refresh token mới
        RefreshToken newRefreshToken = createRefreshToken(user.getId());

        return new TokenResponseDTO(
                newAccessToken,
                newRefreshToken.getToken(),
                "Bearer"
        );
    }

}