package com.sse.controller.schedule;

import com.sse.controller.shift.ShiftRes;
import com.sse.domain.assignment.Assignment;
import com.sse.domain.schedule.Schedule;

import java.time.LocalDate;
import java.util.List;

public record ScheduleRes(
        String id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        List<ShiftRes> shifts,
        List<AssignmentRes> assignments
) {
    public static ScheduleRes from(Schedule schedule, List<Assignment> assignments) {
        return new ScheduleRes(
                schedule.getId(),
                schedule.getName(),
                schedule.getStartDate(),
                schedule.getEndDate(),
                schedule.getShifts().stream().map(ShiftRes::from).toList(),
                assignments.stream().map(AssignmentRes::from).toList()
        );
    }
}
