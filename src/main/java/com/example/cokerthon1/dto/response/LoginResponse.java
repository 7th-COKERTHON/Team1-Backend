package com.example.cokerthon1.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
    private String accessToken; // 프론트에게 줄 자유이용권
}