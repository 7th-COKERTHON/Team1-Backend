package com.example.cokerthon1.repository;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.domain.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ImageRepository extends JpaRepository<Image, Long> {
    boolean existsByMemberAndTimeSlotAndCreatedAt(
            Member member, TimeSlot timeSlot, LocalDate createdAt);

    @Query("""
        select distinct i.createdAt
        from Image i
        where i.member.memberId = :memberId
          and i.createdAt between :start and :end
        order by i.createdAt
    """)
    List<LocalDate> findDistinctCreatedAtByMemberIdAndCreatedAtBetween(
            @Param("memberId") Long memberId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    Optional<Image> findByMember_MemberIdAndCreatedAtAndTimeSlot(Long memberId, LocalDate createdAt, TimeSlot timeSlot);

    @Query("SELECT i FROM Image i JOIN FETCH i.member ORDER BY i.createdAt DESC, i.imageId DESC")
    List<Image> findAllWithMemberOrderByCreatedAtDesc();
}
