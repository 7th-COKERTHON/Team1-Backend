package com.example.cokerthon1.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long imageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private String whiteImageUrl;

    @Column(nullable = false)
    private String blackImageUrl;

    @Column(name = "created_at", nullable = false, columnDefinition = "date")
    private LocalDate createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimeSlot timeSlot;

    @Builder
    public Image(Member member, String whiteImageUrl, String blackImageUrl, LocalDate createdAt, TimeSlot timeSlot) {
        this.member = member;
        this.whiteImageUrl = whiteImageUrl;
        this.blackImageUrl = blackImageUrl;
        this.createdAt = createdAt;
        this.timeSlot = timeSlot;
    }
}
