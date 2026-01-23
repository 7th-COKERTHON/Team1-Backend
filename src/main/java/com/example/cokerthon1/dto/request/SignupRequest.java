package com.example.cokerthon1.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SignupRequest(
        @NotBlank(message = "닉네임은 필수입니다.")
        String nickname
) {
}
