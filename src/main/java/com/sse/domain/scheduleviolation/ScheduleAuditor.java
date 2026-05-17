package com.sse.domain.scheduleviolation;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.employee.Employee;
import com.sse.domain.schedule.Schedule;
import com.sse.domain.scheduleviolation.rules.RuleViolationResult;
import com.sse.domain.scheduleviolation.rules.ScheduleContext;
import com.sse.domain.scheduleviolation.rules.ScheduleRule;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ScheduleAuditor {

    private final List<ScheduleRule> scheduleRules;

    public ScheduleAuditor(List<ScheduleRule> scheduleRules) {
        this.scheduleRules = scheduleRules;
    }

    public ScheduleViolationResult audit(Schedule schedule, List<Assignment> assignments, List<Employee> employees) {
        // TODO: validate if the assignments belong to the schedule

        var violations = new ArrayList<RuleViolationResult>();

        var shifts = schedule.getShifts();

        var scheduleContext = ScheduleContext.of(shifts, assignments, employees);
        scheduleRules.forEach(rule -> violations.addAll(rule.evaluate(scheduleContext)));

        return new ScheduleViolationResult(
                schedule.getId(),
                Instant.now().truncatedTo(ChronoUnit.SECONDS),
                violations);
    }
}
