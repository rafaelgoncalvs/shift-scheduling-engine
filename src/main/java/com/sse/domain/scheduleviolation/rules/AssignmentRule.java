package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.util.List;

public interface AssignmentRule {
    List<RuleViolationResult> evaluate(Employee employee, List<Shift> employeeShifts);
}
