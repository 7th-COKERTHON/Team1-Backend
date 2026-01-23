package com.example.cokerthon1.dto.response;

import com.example.cokerthon1.domain.Friend;
import com.example.cokerthon1.domain.FriendStatus;
import lombok.Builder;

public class FriendResDto {

    @Builder
    public record CreateResDto(
            Long friendId,
            FriendStatus status
    ) {
        public static CreateResDto from(Friend friend) {
            return CreateResDto.builder()
                    .friendId(friend.getId())
                    .status(friend.getStatus())
                    .build();
        }
    }
}
