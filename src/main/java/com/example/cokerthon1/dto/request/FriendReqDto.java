package com.example.cokerthon1.dto.request;


import com.example.cokerthon1.domain.FriendStatus;
import jakarta.validation.constraints.NotNull;

public class FriendReqDto {

    public record CreateDto(
            @NotNull(message = "친구 요청 대상 id는 필수입니다.")
            Long targetMemberId
    ) {
    }

    public record UpdateDto(
            @NotNull(message = "상태는 필수입니다.")
            FriendStatus status
    ) {
    }
}
