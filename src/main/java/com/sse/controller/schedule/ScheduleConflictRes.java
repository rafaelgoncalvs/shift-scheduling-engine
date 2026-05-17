package com.sse.controller.schedule;

import com.sse.domain.scheduleviolation.ScheduleViolationResult;

import java.time.Instant;
import java.util.List;

public record ScheduleConflictRes(
        String scheduleId,
        Instant evaluatedAt,
        int totalViolations,
        List<RuleViolationRes> violations
) {

    public static ScheduleConflictRes from(ScheduleViolationResult result) {
        return new ScheduleConflictRes(
                result.scheduleId(),
                result.evaluatedAt(),
                result.totalViolations(),
                result.violations().stream().map(RuleViolationRes::from).toList()
        );
    }
}
