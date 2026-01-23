package com.example.cokerthon1.domain;

import java.time.LocalTime;

public enum TimeSlot {
    AM(LocalTime.of(6, 0), LocalTime.of(11, 59, 59)),
    PM(LocalTime.of(12, 0), LocalTime.of(17, 59, 59)),
    NIGHT(LocalTime.of(18, 0), LocalTime.of(5, 59, 59));

    private final LocalTime start;
    private final LocalTime end;

    TimeSlot(LocalTime start, LocalTime end) {
        this.start = start;
        this.end = end;
    }

    public static TimeSlot from(LocalTime time) {
        if (!time.isBefore(LocalTime.of(6, 0)) && !time.isAfter(LocalTime.of(11, 59, 59))) {
            return AM;
        } else if (!time.isBefore(LocalTime.of(12, 0)) && !time.isAfter(LocalTime.of(17, 59, 59))) {
            return PM;
        } else {
            return NIGHT;
        }
    }
}
