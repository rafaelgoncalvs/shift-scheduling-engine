package com.sse.domain.scheduleautoassign;

import com.sse.domain.employee.Employee;
import com.sse.domain.scheduleviolation.rules.EmployeeRule;
import com.sse.domain.shift.Shift;

import java.util.ArrayList;
import java.util.List;

public class AssignmentAuditor {

    private final List<EmployeeRule> employeeRules;

    public AssignmentAuditor(List<EmployeeRule> employeeRules) {
        this.employeeRules = employeeRules;
    }

    public boolean canAssign(Employee employee, Shift shift, List<Shift> existingShifts) {
        var trialShifts = new ArrayList<>(existingShifts != null ? existingShifts : List.of());
        trialShifts.add(shift);

        return employeeRules.stream()
                .allMatch(r -> r.evaluate(employee, trialShifts).isEmpty());
    }
}
