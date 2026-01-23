package com.example.cokerthon1.dto.response;

import com.example.cokerthon1.domain.Image;
import com.example.cokerthon1.domain.TimeSlot;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ImageUploadResponse {
    private Long imageId;
    private String whiteImageUrl;
    private String blackImageUrl;
    private TimeSlot timeSlot;
    private LocalDateTime createdAt;

    public static ImageUploadResponse from(Image image) {
        return ImageUploadResponse.builder()
                .imageId(image.getImageId())
                .whiteImageUrl(image.getWhiteImageUrl())
                .blackImageUrl(image.getBlackImageUrl())
                .timeSlot(image.getTimeSlot())
                .createdAt(image.getCreatedAt())
                .build();
    }
}
