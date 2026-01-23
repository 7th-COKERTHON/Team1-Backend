package com.example.cokerthon1.repository;

import com.example.cokerthon1.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    // 이메일로 이미 가입한 사람인지 찾아보는 기능
    Optional<Member> findByEmail(String email);
}
