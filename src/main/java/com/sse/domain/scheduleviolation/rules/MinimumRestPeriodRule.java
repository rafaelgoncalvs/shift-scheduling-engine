package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MinimumRestPeriodRule implements EmployeeRule {

    private static final String RULE_TYPE = "REST_VIOLATION";
    private static final Duration MINIMUM_REST = Duration.ofHours(11);

    @Override
    public List<RuleViolationResult> evaluate(Employee employee, List<Shift> employeeShifts) {
        if (employee == null) return List.of();
        if (employeeShifts == null || employeeShifts.isEmpty()) return List.of();

        var violations = new ArrayList<RuleViolationResult>();

        var sortedShifts = employeeShifts.stream()
                .sorted(Comparator.comparing(Shift::getStartDatetime))
                .toList();

        for (int i = 0; i < sortedShifts.size() - 1; i++) {
            var currentShift = sortedShifts.get(i);
            var nextShift = sortedShifts.get(i + 1);

            var rest = Duration.between(currentShift.getEndDatetime(), nextShift.getStartDatetime());

            if (rest.compareTo(MINIMUM_REST) < 0) {
                violations.add(new RuleViolationResult(
                        RULE_TYPE,
                        RuleSeverity.ERROR,
                        "%s has less than 11 hours rest before shift %s".formatted(employee.getName(), nextShift.getId()),
                        employee.getId(),
                        List.of(currentShift.getId(), nextShift.getId())
                ));
            }
        }

        return violations;
    }
}
