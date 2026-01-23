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

    @Builder
    public record UpdateResDto(
            Long friendId,
            FriendStatus status
    ) {
        public static UpdateResDto from(Friend friend) {
            return UpdateResDto.builder()
                    .friendId(friend.getId())
                    .status(friend.getStatus())
                    .build();
        }
    }

    @Builder
    public record ListResDto(
            Long friendId,
            Long friendMemberId,
            String friendName,
            String friendNickname,
            FriendStatus status,
            boolean isRequester
    ) {
        public static ListResDto from(Friend friend, Long myMemberId) {
            // 상대방 정보 추출 (내가 memberA면 상대방은 memberB, 그 반대도 마찬가지)
            boolean isMemberA = friend.getMemberA().getMemberId().equals(myMemberId);
            var friendMember = isMemberA ? friend.getMemberB() : friend.getMemberA();

            return ListResDto.builder()
                    .friendId(friend.getId())
                    .friendMemberId(friendMember.getMemberId())
                    .friendName(friendMember.getName())
                    .friendNickname(friendMember.getNickname())
                    .status(friend.getStatus())
                    .isRequester(friend.getRequesterId().equals(myMemberId))
                    .build();
        }
    }
}
