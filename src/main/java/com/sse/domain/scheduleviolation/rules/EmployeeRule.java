package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.util.List;

public interface EmployeeRule extends ScheduleRule {

    @Override
    default List<RuleViolationResult> evaluate(ScheduleContext context) {
        return context.employeeShiftsMap().entrySet().stream()
                .flatMap(e -> evaluate(e.getKey(), e.getValue()).stream())
                .toList();
    }

    List<RuleViolationResult> evaluate(Employee employee, List<Shift> shifts);
}
