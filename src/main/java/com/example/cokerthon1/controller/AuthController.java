package com.example.cokerthon1.controller;

import com.example.cokerthon1.dto.request.GoogleLoginRequest;
import com.example.cokerthon1.dto.response.LoginResponse;
import com.example.cokerthon1.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/google")
    public LoginResponse login(@RequestBody GoogleLoginRequest request) {
        // 서비스가 만들어준 LoginResponse(토큰)를 그대로 프론트에게 전달
        return authService.googleLogin(request);
    }
}