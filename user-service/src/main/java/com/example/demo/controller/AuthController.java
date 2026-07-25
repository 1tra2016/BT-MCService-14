package com.example.demo.controller;

import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.user.LoginRequestDTO;
import com.example.demo.dto.user.LoginResponseDTO;
import com.example.demo.dto.user.UserRegisterRequestDTO;
import com.example.demo.dto.user.UserResponseDTO;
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
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO request
    ) {
        return ResponseEntity.ok(service.login(request));
    }
}