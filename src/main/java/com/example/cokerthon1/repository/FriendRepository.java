package com.example.cokerthon1.repository;

import com.example.cokerthon1.domain.Friend;
import com.example.cokerthon1.domain.FriendStatus;
import com.example.cokerthon1.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FriendRepository extends JpaRepository<Friend, Long> {
    boolean existsByMemberAAndMemberB(Member memberA, Member memberB);

    @Query("SELECT f FROM Friend f JOIN FETCH f.memberA JOIN FETCH f.memberB WHERE (f.memberA.memberId = :memberId OR f.memberB.memberId = :memberId) AND f.status IN :statuses ORDER BY CASE WHEN f.status = com.example.cokerthon1.domain.FriendStatus.PENDING THEN 0 ELSE 1 END")
    List<Friend> findAllByMemberIdAndStatusIn(@Param("memberId") Long memberId, @Param("statuses") List<FriendStatus> statuses);

    @Query("SELECT CASE WHEN f.memberA.memberId = :memberId THEN f.memberB.memberId ELSE f.memberA.memberId END FROM Friend f WHERE (f.memberA.memberId = :memberId OR f.memberB.memberId = :memberId) AND f.status = com.example.cokerthon1.domain.FriendStatus.ACCEPTED")
    List<Long> findAcceptedFriendMemberIds(@Param("memberId") Long memberId);
}
