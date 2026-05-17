package com.sse.domain.scheduleviolation;

import com.sse.domain.scheduleviolation.rules.RuleViolationResult;

import java.time.Instant;
import java.util.List;

public record ScheduleViolationResult(
        String scheduleId,
        Instant evaluatedAt,
        List<RuleViolationResult> violations
) {

    public int totalViolations() {
        return violations != null ? violations.size() : 0;
    }

    @Override
    public List<RuleViolationResult> violations() {
        return violations != null ? violations : List.of();
    }
}
