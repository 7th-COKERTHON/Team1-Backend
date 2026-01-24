package com.example.cokerthon1.repository;

import com.example.cokerthon1.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    // 이메일로 이미 가입한 사람인지 찾아보는 기능
    Optional<Member> findByEmail(String email);

    // 닉네임에 특정 문자열이 포함된 회원 목록 검색
    List<Member> findByNicknameContaining(String nickname);
}
