package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.dto.request.SignupRequest;
import com.example.cokerthon1.global.exception.AppException;
import com.example.cokerthon1.global.security.jwt.JwtTokenProvider;
import com.example.cokerthon1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.example.cokerthon1.global.exception.CommonErrorCode.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final JwtTokenProvider jwtTokenProvider;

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
}
