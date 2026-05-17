package com.sse.controller.employee;

import com.sse.domain.employee.AvailabilityWindow;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityWindowDto(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {

    public static AvailabilityWindowDto from(AvailabilityWindow window) {
        return new AvailabilityWindowDto(window.dayOfWeek(), window.startTime(), window.endTime());
    }

    public AvailabilityWindow toDomain() {
        return new AvailabilityWindow(dayOfWeek, startTime, endTime);
    }
}
