package com.example.demo.controller;

import com.example.demo.dto.user.UserRegisterRequest;
import com.example.demo.dto.user.UserResponse;
import com.example.demo.service.AuthService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public UserResponse register(
            @RequestBody UserRegisterRequest request
    ){
        return service.register(request);
    }

    @GetMapping("/test-token")
    public String testToken(
            @RequestParam String username
    ){
        return service.generateToken(username);
    }
}