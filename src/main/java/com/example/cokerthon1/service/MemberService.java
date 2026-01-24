package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Friend;
import com.example.cokerthon1.domain.FriendStatus;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.dto.request.SignupRequest;
import com.example.cokerthon1.dto.response.MemberSearchResponse;
import com.example.cokerthon1.global.exception.AppException;
import com.example.cokerthon1.global.security.jwt.JwtTokenProvider;
import com.example.cokerthon1.repository.FriendRepository;
import com.example.cokerthon1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.example.cokerthon1.global.exception.CommonErrorCode.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final FriendRepository friendRepository;

    @Transactional
    public String signup(String tempToken, SignupRequest request) {
        // 1. 토큰 검증
        if (!jwtTokenProvider.validateToken(tempToken)) {
            throw new AppException(INVALID_TOKEN);
        }

        // 2. 토큰 타입 확인 (TEMP 토큰인지)
        String tokenType = jwtTokenProvider.getTokenType(tempToken);
        if (!"TEMP".equals(tokenType)) {
            throw new AppException(INVALID_TOKEN_TYPE);
        }

        // 3. 토큰에서 정보 추출
        String email = jwtTokenProvider.getEmail(tempToken);
        String name = jwtTokenProvider.getName(tempToken);

        // 4. 이미 가입된 이메일인지 확인
        if (memberRepository.findByEmail(email).isPresent()) {
            throw new AppException(EMAIL_ALREADY_EXISTS);
        }

        // 5. 회원 생성
        Member member = Member.builder()
                .email(email)
                .name(name)
                .nickname(request.nickname())
                .build();

        memberRepository.save(member);

        // 6. 액세스 토큰 발급
        return jwtTokenProvider.createToken(member.getMemberId());
    }

    public List<MemberSearchResponse> searchMembers(String nickname, Long myMemberId) {
        // 1. 닉네임으로 유저 검색 (본인 제외)
        List<Member> searchResults = memberRepository.findByNicknameContaining(nickname).stream()
                .filter(m -> !m.getMemberId().equals(myMemberId))
                .toList();

        // 2. 나의 친구 관계 데이터 가져오기
        List<FriendStatus> statuses = List.of(FriendStatus.PENDING, FriendStatus.ACCEPTED);
        List<Friend> myFriends = friendRepository.findAllByMemberIdAndStatusIn(myMemberId, statuses);

        // 3. 상대방 ID를 키로 하는 Map 생성
        Map<Long, Friend> friendMap = myFriends.stream()
                .collect(Collectors.toMap(
                        f -> f.getMemberA().getMemberId().equals(myMemberId) ?
                                f.getMemberB().getMemberId() : f.getMemberA().getMemberId(),
                        f -> f
                ));

        // 4. 결과 매핑 및 요청하신 순서대로 정렬
        return searchResults.stream()
                .map(member -> MemberSearchResponse.of(member, friendMap.get(member.getMemberId()), myMemberId))
                .sorted(Comparator.comparingInt(MemberSearchResponse::priority)) // 우선순위 정렬
                .toList();
    }
}
