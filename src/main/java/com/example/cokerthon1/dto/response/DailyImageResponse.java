package com.example.cokerthon1.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DailyImageResponse {
    private TimeSlotImage am;
    private TimeSlotImage pm;
    private TimeSlotImage night;

    @Getter
    @Builder
    public static class TimeSlotImage {
        private String whiteImageUrl;
        private String blackImageUrl;
    }
}
