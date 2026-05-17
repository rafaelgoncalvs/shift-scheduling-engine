package com.sse.domain.scheduleviolation.rules;

import java.util.List;

public record RuleViolationResult(
        String rule,
        RuleSeverity severity,
        String message,
        String affectedEmployeeId,
        List<String> affectedShiftIds
) {
}
