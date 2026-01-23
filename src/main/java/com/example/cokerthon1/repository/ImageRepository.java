package com.example.cokerthon1.repository;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.domain.Member;
import com.example.cokerthon1.domain.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface ImageRepository extends JpaRepository<Image, Long> {
    boolean existsByMemberAndTimeSlotAndCreatedAt(
            Member member, TimeSlot timeSlot, LocalDate createdAt);
}
