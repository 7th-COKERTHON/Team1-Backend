package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Friend;
import com.example.cokerthon1.domain.FriendStatus;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.dto.request.FriendReqDto;
import com.example.cokerthon1.dto.response.FriendResDto;
import com.example.cokerthon1.global.exception.AppException;
import com.example.cokerthon1.repository.FriendRepository;
import com.example.cokerthon1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Transactional
    public FriendResDto.UpdateResDto updateFriendStatus(Long friendId, Long memberId, FriendReqDto.UpdateDto dto) {
        // 1. Friend 조회
        Friend friend = friendRepository.findById(friendId)
                .orElseThrow(() -> new AppException(FRIEND_NOT_FOUND));

        // 2. 요청 받은 사람인지 검증
        // - memberId가 memberA 또는 memberB 중 하나여야 하고
        // - requesterId와 달라야 함 (요청을 받은 사람만 수락/거절 가능)
        Long memberAId = friend.getMemberA().getMemberId();
        Long memberBId = friend.getMemberB().getMemberId();
        boolean isMemberOfFriendRequest = memberId.equals(memberAId) || memberId.equals(memberBId);
        boolean isReceiver = !friend.getRequesterId().equals(memberId);

        if (!isMemberOfFriendRequest || !isReceiver) {
            throw new AppException(NOT_FRIEND_REQUEST_RECEIVER);
        }

        // 3. 이미 처리된 요청인지 검증 (status == PENDING)
        if (friend.getStatus() != FriendStatus.PENDING) {
            throw new AppException(ALREADY_PROCESSED_REQUEST);
        }

        // 4. ACCEPTED 또는 REJECTED만 허용
        if (dto.status() == FriendStatus.PENDING) {
            throw new AppException(INVALID_FRIEND_STATUS);
        }

        // 5. 상태 업데이트
        friend.updateStatus(dto.status());

        // 5. 응답 반환
        return FriendResDto.UpdateResDto.from(friend);
    }

    public List<FriendResDto.ListResDto> getFriendList(Long memberId) {
        List<FriendStatus> statuses = List.of(FriendStatus.PENDING, FriendStatus.ACCEPTED);
        List<Friend> friends = friendRepository.findAllByMemberIdAndStatusIn(memberId, statuses);
        return friends.stream()
                .map(f -> FriendResDto.ListResDto.from(f, memberId))
                .toList();
    }
}
