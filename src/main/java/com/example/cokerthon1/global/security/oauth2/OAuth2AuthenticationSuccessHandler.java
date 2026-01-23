package com.example.cokerthon1.global.security.oauth2;

import com.example.cokerthon1.global.security.jwt.JwtTokenProvider;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.frontend-url}")
    private String frontendUrl; // 기본값 (Vercel 주소)

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        CustomOAuth2User user = (CustomOAuth2User) authentication.getPrincipal();

        // 1. 요청이 어디서 왔는지 확인 (프론트엔드 도메인 감지)
        String referer = request.getHeader("Referer");
        String baseRedirectUrl = frontendUrl; // 기본은 Vercel

        // 만약 로컬 환경(localhost)에서 온 요청이라면 리다이렉트 베이스 주소를 로컬로 변경
        if (referer != null && referer.contains("localhost")) {
            baseRedirectUrl = "http://localhost:5173"; // 프론트 로컬 포트에 맞게 수정하세요 (3000 또는 5173 등)
        }

        String targetUrl;

        if (user.isNewUser()) {
            // 신규 회원 - 감지된 baseRedirectUrl 사용
            String tempToken = jwtTokenProvider.createTempToken(user.getEmail(), user.getName());
            targetUrl = UriComponentsBuilder.fromUriString(baseRedirectUrl + "/signup/nickname")
                    .queryParam("token", tempToken)
                    .build().toUriString();
        } else {
            // 기존 회원 - 감지된 baseRedirectUrl 사용
            String accessToken = jwtTokenProvider.createToken(user.getMemberId());
            targetUrl = UriComponentsBuilder.fromUriString(baseRedirectUrl + "/feed")
                    .queryParam("token", accessToken)
                    .build().toUriString();
        }

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}