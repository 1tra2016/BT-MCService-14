package com.example.demo.controller;

import com.example.demo.dto.user.*;
import com.example.demo.service.AuthService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public UserResponseDTO register(
            @RequestBody UserRegisterRequestDTO request
    ){
        return service.register(request);
    }

    @GetMapping("/test-token")
    public String testToken(
            @RequestParam String username
    ){
        return service.generateToken(username);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(
            @RequestBody LoginRequestDTO request
    ) {
        return ResponseEntity.ok(service.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refresh(
            @RequestBody RefreshTokenRequestDTO request) {
        return ResponseEntity.ok(service.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader("Authorization") String authorizationHeader) {

        String token = authorizationHeader.substring(7);
        service.logout(token);

        return ResponseEntity.ok().build();
    }

}