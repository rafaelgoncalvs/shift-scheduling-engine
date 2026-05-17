package com.sse.controller.schedule;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sse.domain.scheduleviolation.rules.RuleSeverity;
import com.sse.domain.scheduleviolation.rules.RuleViolationResult;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RuleViolationRes(
        String rule,
        RuleSeverity severity,
        String message,
        String affectedEmployeeId,
        List<String> affectedShiftIds
) {

    public static RuleViolationRes from(RuleViolationResult v) {
        return new RuleViolationRes(
                v.rule(),
                v.severity(),
                v.message(),
                v.affectedEmployeeId(),
                v.affectedShiftIds()
        );
    }
}
