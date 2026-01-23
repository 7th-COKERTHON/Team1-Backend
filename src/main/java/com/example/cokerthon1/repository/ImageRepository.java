package com.example.cokerthon1.repository;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.domain.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface ImageRepository extends JpaRepository<Image, Long> {
    boolean existsByMemberAndTimeSlotAndCreatedAtBetween(
            Member member, TimeSlot timeSlot, LocalDateTime start, LocalDateTime end);
}
