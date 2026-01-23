package com.example.cokerthon1.service;

import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.dto.request.GoogleLoginRequest;
import com.example.cokerthon1.dto.response.LoginResponse;
import com.example.cokerthon1.global.exception.AppException;
import com.example.cokerthon1.global.exception.CommonErrorCode;
import com.example.cokerthon1.global.jwt.JwtTokenProvider;
import com.example.cokerthon1.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MemberRepository memberRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public LoginResponse googleLogin(GoogleLoginRequest request) {
        // 1. 구글 검증 URL
        String googleApiUrl = "https://oauth2.googleapis.com/tokeninfo?id_token=" + request.getIdToken();
        RestTemplate restTemplate = new RestTemplate();

        try {
            // 2. 구글 API 호출
            Map<String, Object> googleResponse = restTemplate.getForObject(googleApiUrl, Map.class);

            // 3. 검증 실패 시 (응답 없거나 이메일 없음) -> AppException 던지기
            if (googleResponse == null || googleResponse.get("email") == null) {
                // 팀원이 만든 에러 코드 'UNAUTHORIZED' 사용
                throw new AppException(CommonErrorCode.UNAUTHORIZED);
            }

            String googleEmail = (String) googleResponse.get("email");
            String googleName = (String) googleResponse.get("name");

            // 4. 회원가입 or 로그인
            Member member = memberRepository.findByEmail(googleEmail)
                    .orElseGet(() -> {
                        Member newMember = Member.builder()
                                .email(googleEmail)
                                .name(googleName)
                                .nickname(googleName) // 초기 닉네임은 구글 이름으로
                                .build();
                        return memberRepository.save(newMember);
                    });

            // 5. 토큰 발급 (getId() -> getMemberId()로 변경됨에 주의!)
            String accessToken = jwtTokenProvider.createToken(member.getMemberId());

            return new LoginResponse(accessToken);

        } catch (AppException e) {
            // 이미 우리가 잡은 에러(인증 실패 등)는 그대로 던짐
            throw e;
        } catch (Exception e) {
            // 그 외 예상치 못한 에러는 'INTERNAL_SERVER_ERROR'로 감싸서 던짐
            e.printStackTrace(); // 서버 로그에 에러 내용 남기기
            throw new AppException(CommonErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}