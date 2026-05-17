package com.sse.controller.shift;

import com.sse.domain.shift.Shift;

import java.time.LocalDateTime;
import java.util.List;

public record ShiftRes(
        String id,
        LocalDateTime startDatetime,
        LocalDateTime endDatetime,
        String location,
        int requiredHeadcount,
        List<String> requiredSkills
) {
    public static ShiftRes from(Shift shift) {
        return new ShiftRes(
                shift.getId(),
                shift.getStartDatetime(),
                shift.getEndDatetime(),
                shift.getLocation(),
                shift.getRequiredHeadcount(),
                shift.getRequiredSkills()
        );
    }
}
