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
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        CustomOAuth2User user = (CustomOAuth2User) authentication.getPrincipal();

        String targetUrl;

        if (user.isNewUser()) {
            // 신규 회원 - 임시 토큰 발급 후 닉네임 설정 페이지로
            String tempToken = jwtTokenProvider.createTempToken(user.getEmail(), user.getName());
            targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/signup/nickname")
                    .queryParam("token", tempToken)
                    .build().toUriString();
        } else {
            // 기존 회원 - 액세스 토큰 발급 후 피드로
            String accessToken = jwtTokenProvider.createToken(user.getMemberId());
            targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/feed")
                    .queryParam("token", accessToken)
                    .build().toUriString();
        }

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
