package com.example.cokerthon1.repository;

import com.example.cokerthon1.domain.Friend;
import com.example.cokerthon1.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FriendRepository extends JpaRepository<Friend, Long> {
    boolean existsByMemberAAndMemberB(Member memberA, Member memberB);
}
