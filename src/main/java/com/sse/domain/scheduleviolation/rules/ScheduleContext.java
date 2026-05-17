package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ScheduleContext {

    private final Map<Employee, List<Shift>> employeeShiftsMap;
    private final Map<Shift, List<Assignment>> shiftAssigmentsMap;

    public static ScheduleContext of(List<Shift> shifts, List<Employee> employees) {
        return ScheduleContext.of(shifts, List.of(), employees);
    }

    public static ScheduleContext of(List<Shift> shifts, List<Assignment> assignments, List<Employee> employees) {
        return new ScheduleContext(shifts, assignments, employees);
    }

    private ScheduleContext(List<Shift> shifts, List<Assignment> assignments, List<Employee> employees) {
        var safeEmployees = employees != null ? employees : List.<Employee>of();
        var safeShifts = shifts != null ? shifts : List.<Shift>of();
        var safeAssignments = assignments != null ? assignments : List.<Assignment>of();

        var employeesById = safeEmployees.stream().collect(Collectors.toMap(Employee::getId, Function.identity()));
        var shiftsById = safeShifts.stream().collect(Collectors.toMap(Shift::getId, Function.identity()));

        var shiftsByEmployeeId = safeAssignments.stream()
                .filter(a -> employeesById.containsKey(a.getEmployeeId()))
                .filter(a -> shiftsById.containsKey(a.getShiftId()))
                .collect(Collectors.groupingBy(
                        Assignment::getEmployeeId,
                        Collectors.mapping(a -> shiftsById.get(a.getShiftId()), Collectors.toList())
                ));

        this.employeeShiftsMap = safeEmployees.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        employee -> List.copyOf(shiftsByEmployeeId.getOrDefault(employee.getId(), List.of()))
                ));

        var assignmentsByShiftId = safeAssignments.stream()
                .filter(a -> shiftsById.containsKey(a.getShiftId()))
                .collect(Collectors.groupingBy(Assignment::getShiftId));

        this.shiftAssigmentsMap = safeShifts.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        shift -> List.copyOf(assignmentsByShiftId.getOrDefault(shift.getId(), List.of()))
                ));
    }

    public Map<Employee, List<Shift>> employeeShiftsMap() {
        return this.employeeShiftsMap;
    }

    public Map<Shift, List<Assignment>> shiftAssigmentsMap() {
        return shiftAssigmentsMap;
    }
}
