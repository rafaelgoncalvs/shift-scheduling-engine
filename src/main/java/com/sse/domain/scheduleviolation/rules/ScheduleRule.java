package com.sse.domain.scheduleviolation.rules;

import java.util.List;

public interface ScheduleRule {
    List<RuleViolationResult> evaluate(ScheduleContext context);
}
