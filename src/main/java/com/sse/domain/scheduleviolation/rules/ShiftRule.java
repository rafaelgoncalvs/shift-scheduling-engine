package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.shift.Shift;

import java.util.List;

public interface ShiftRule extends ScheduleRule {

    @Override
    default List<RuleViolationResult> evaluate(ScheduleContext context) {
        return context.shiftAssigmentsMap().entrySet().stream()
                .flatMap(s -> evaluate(s.getKey(), s.getValue()).stream())
                .toList();
    }

    List<RuleViolationResult> evaluate(Shift shift, List<Assignment> shiftAssignments);
}
