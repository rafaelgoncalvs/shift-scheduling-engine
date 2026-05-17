package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.shift.Shift;

import java.util.ArrayList;
import java.util.List;

public class MinimumHeadcountRule implements ShiftRule {

    private static final String RULE_TYPE = "UNDERSTAFFED";

    @Override
    public List<RuleViolationResult> evaluate(Shift shift, List<Assignment> shiftAssignments) {
        if (shift == null) return List.of();
        if (shiftAssignments == null) return List.of();

        var violations = new ArrayList<RuleViolationResult>();

        if (shift.getRequiredHeadcount() > shiftAssignments.size()) {
            violations.add(new RuleViolationResult(
                    RULE_TYPE,
                    RuleSeverity.WARNING,
                    "Shift %s requires %d employees but only %d are assigned".formatted(
                            shift.getId(), shift.getRequiredHeadcount(), shiftAssignments.size()),
                    null,
                    List.of(shift.getId())
            ));
        }

        return violations;
    }
}
