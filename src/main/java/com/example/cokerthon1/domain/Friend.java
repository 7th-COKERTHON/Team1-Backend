package com.example.cokerthon1.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
@Table(name = "friend", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"member_a_id", "member_b_id"})
})
public class Friend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_a_id")
    private Member memberA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_b_id")
    private Member memberB;

    @Column(name = "requester_id", nullable = false)
    private Long requesterId;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private FriendStatus status = FriendStatus.PENDING;

    public static Friend create(Member memberA, Member memberB, Long requesterId) {
        return Friend.builder()
                .memberA(memberA)
                .memberB(memberB)
                .requesterId(requesterId)
                .build();
    }

    public void updateStatus(FriendStatus status) {
        this.status = status;
    }
}
