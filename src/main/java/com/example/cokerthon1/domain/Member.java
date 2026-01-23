package com.example.cokerthon1.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    // 변수명은 memberId, DB 컬럼명은 member_id로 설정
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long memberId;

    @Column(nullable = false, unique = true)
    private String email;    // 로그인 아이디

    @Column(nullable = false)
    private String name;     // 실명

    private String nickname; // 별명

    @Builder
    public Member(String email, String name, String nickname) {
        this.email = email;
        this.name = name;
        this.nickname = nickname;
    }

    // 닉네임 변경 편의 메서드
    public void updateNickname(String newNickname) {
        this.nickname = newNickname;
    }
}
