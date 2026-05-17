package com.sse.domain.employee;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityWindow(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
}
