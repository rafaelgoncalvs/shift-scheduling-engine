package com.sse.controller.schedule;

import com.sse.domain.assignment.Assignment;

public record AssignmentRes(
        String id,
        String employeeId,
        String shiftId,
        String scheduleId
) {
    public static AssignmentRes from(Assignment assignment) {
        return new AssignmentRes(
                assignment.getId(),
                assignment.getEmployeeId(),
                assignment.getShiftId(),
                assignment.getScheduleId()
        );
    }
}
