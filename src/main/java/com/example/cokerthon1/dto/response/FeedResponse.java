package com.example.cokerthon1.dto.response;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.domain.TimeSlot;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class FeedResponse {
    private Long imageId;
    private Long memberId;
    private String nickname;
    private String whiteImageUrl;
    private String blackImageUrl;
    private TimeSlot timeSlot;
    private LocalDate createdAt;

    public static FeedResponse from(Image image, boolean isFriend) {
        return FeedResponse.builder()
                .imageId(image.getImageId())
                .memberId(image.getMember().getMemberId())
                .nickname(image.getMember().getNickname())
                .whiteImageUrl(image.getWhiteImageUrl())
                .blackImageUrl(isFriend ? image.getBlackImageUrl() : null)
                .timeSlot(image.getTimeSlot())
                .createdAt(image.getCreatedAt())
                .build();
    }
}
