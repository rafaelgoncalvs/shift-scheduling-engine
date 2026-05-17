package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.util.ArrayList;
import java.util.List;

public class SkillMatchRule implements EmployeeRule {

    private static final String RULE_TYPE = "SKILL_MISMATCH";

    @Override
    public List<RuleViolationResult> evaluate(Employee employee, List<Shift> employeeShifts) {
        if (employee == null) return List.of();
        if (employeeShifts == null || employeeShifts.isEmpty()) return List.of();

        var violations = new ArrayList<RuleViolationResult>();

        for (var shift : employeeShifts) {
            if (shift.getRequiredSkills().isEmpty()) continue;

            var missingSkills = employee.missingSkillsFor(shift.getRequiredSkills());
            if (missingSkills.isEmpty()) continue;

            violations.add(new RuleViolationResult(
                    RULE_TYPE,
                    RuleSeverity.ERROR,
                    "%s lacks required skills for shift %s: %s".formatted(employee.getName(), shift.getId(), String.join(", ", missingSkills)),
                    employee.getId(),
                    List.of(shift.getId())
            ));
        }

        return violations;
    }
}
