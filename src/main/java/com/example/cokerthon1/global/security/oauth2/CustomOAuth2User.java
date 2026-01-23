package com.example.cokerthon1.global.security.oauth2;

import com.example.cokerthon1.domain.Member;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;

import java.util.Collection;
import java.util.Map;

public class CustomOAuth2User extends DefaultOAuth2User {

    private final Member member;
    private final boolean isNewUser;

    // 기존 회원용 생성자
    public CustomOAuth2User(Collection<? extends GrantedAuthority> authorities,
                            Map<String, Object> attributes,
                            String nameAttributeKey,
                            Member member) {
        super(authorities, attributes, nameAttributeKey);
        this.member = member;
        this.isNewUser = false;
    }

    // 신규 회원용 생성자 (Member 없이)
    public CustomOAuth2User(Collection<? extends GrantedAuthority> authorities,
                            Map<String, Object> attributes,
                            String nameAttributeKey,
                            boolean isNewUser) {
        super(authorities, attributes, nameAttributeKey);
        this.member = null;
        this.isNewUser = isNewUser;
    }

    public Long getMemberId() {
        return member != null ? member.getMemberId() : null;
    }

    public Member getMember() {
        return member;
    }

    public String getEmail() {
        return member != null ? member.getEmail() : (String) getAttributes().get("email");
    }

    public String getName() {
        return member != null ? member.getName() : (String) getAttributes().get("name");
    }

    public boolean isNewUser() {
        return isNewUser;
    }
}
