package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.util.ArrayList;
import java.util.List;

public class NoOverlappingShiftsRule implements EmployeeRule {

    private static final String RULE_TYPE = "OVERLAP";

    @Override
    public List<RuleViolationResult> evaluate(Employee employee, List<Shift> employeeShifts) {
        if (employee == null) return List.of();
        if (employeeShifts == null || employeeShifts.isEmpty()) return List.of();

        var violations = new ArrayList<RuleViolationResult>();

        for (int i = 0; i < employeeShifts.size(); i++) {
            for (int j = i + 1; j < employeeShifts.size(); j++) {
                var shiftA = employeeShifts.get(i);
                var shiftB = employeeShifts.get(j);

                if (shiftA.overlaps(shiftB)) {
                    var date = shiftA.getStartDatetime().toLocalDate();
                    violations.add(new RuleViolationResult(
                            RULE_TYPE,
                            RuleSeverity.ERROR,
                            "%s is assigned to overlapping shifts on %s".formatted(employee.getName(), date),
                            employee.getId(),
                            List.of(shiftA.getId(), shiftB.getId())
                    ));
                }
            }
        }

        return violations;
    }
}
