package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Friend;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.dto.request.FriendReqDto;
import com.example.cokerthon1.dto.response.FriendResDto;
import com.example.cokerthon1.global.exception.AppException;
import com.example.cokerthon1.repository.FriendRepository;
import com.example.cokerthon1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.example.cokerthon1.global.exception.CommonErrorCode.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FriendService {

    private final FriendRepository friendRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public FriendResDto.CreateResDto createFriend(Long requesterId, FriendReqDto.CreateDto dto) {
        // 자기 자신에게 친구 요청 검증
        if (requesterId.equals(dto.targetMemberId())) {
            throw new AppException(SELF_FRIEND_REQUEST);
        }

        Member requester = memberRepository.findById(requesterId)
                .orElseThrow(() -> new AppException(MEMBER_NOT_FOUND));

        Member target = memberRepository.findById(dto.targetMemberId())
                .orElseThrow(() -> new AppException(MEMBER_NOT_FOUND));

        // memberA가 항상 작은 ID를 갖도록 정렬 (유니크 제약 조건 일관성)
        Member memberA = requester;
        Member memberB = target;
        if (requester.getMemberId() > target.getMemberId()) {
            memberA = target;
            memberB = requester;
        }

        // 중복 친구 요청 검증
        if (friendRepository.existsByMemberAAndMemberB(memberA, memberB)) {
            throw new AppException(ALREADY_FRIEND);
        }

        Friend friend = Friend.create(memberA, memberB, requesterId);
        friendRepository.save(friend);

        return FriendResDto.CreateResDto.from(friend);
    }
}
