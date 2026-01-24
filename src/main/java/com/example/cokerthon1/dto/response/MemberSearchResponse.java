package com.example.cokerthon1.dto.response;

import com.example.cokerthon1.domain.Friend;
import com.example.cokerthon1.domain.FriendStatus;
import com.example.cokerthon1.domain.Member;

public record MemberSearchResponse(
        Long memberId,
        String nickname,
        String status, // "REQUESTED", "PENDING_APPROVAL", "NONE", "ACCEPTED"
        int priority   // 정렬 우선순위
) {
    public static MemberSearchResponse of(Member member, Friend friend, Long myMemberId) {
        if (friend == null) {
            return new MemberSearchResponse(member.getMemberId(), member.getNickname(), "NONE", 2);
        }

        if (friend.getStatus() == FriendStatus.ACCEPTED) {
            return new MemberSearchResponse(member.getMemberId(), member.getNickname(), "ACCEPTED", 3);
        }

        // PENDING 상태일 때 내가 요청자인지에 따라 구분
        if (friend.getRequesterId().equals(myMemberId)) {
            return new MemberSearchResponse(member.getMemberId(), member.getNickname(), "REQUESTED", 0); // 요청 중
        } else {
            return new MemberSearchResponse(member.getMemberId(), member.getNickname(), "PENDING_APPROVAL", 1); // 수락 대기
        }
    }
}