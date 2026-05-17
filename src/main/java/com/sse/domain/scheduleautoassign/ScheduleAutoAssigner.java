package com.sse.domain.scheduleautoassign;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.employee.Employee;
import com.sse.domain.schedule.Schedule;
import com.sse.domain.shift.Shift;
import java.util.*;
import java.util.stream.Collectors;

public class ScheduleAutoAssigner {

    private final AssignmentAuditor assignmentAuditor;

    public ScheduleAutoAssigner(AssignmentAuditor assignmentAuditor) {
        this.assignmentAuditor = assignmentAuditor;
    }

    public List<Assignment> assign(Schedule schedule, List<Assignment> existingAssignments, List<Employee> employees) {
        // TODO: validate if existing assignments belong to schedule

        var shifts = schedule.getShifts();

        Map<String, Shift> shiftsById = shifts.stream().collect(Collectors.toMap(Shift::getId, s -> s));

        // this map will control the employees already assigned to shifts for performance reasons
        Map<String, Set<String>> employeeIdsByShift = shifts.stream().collect(Collectors.toMap(Shift::getId, s -> new HashSet<>()));
        existingAssignments.forEach(a -> employeeIdsByShift.get(a.getShiftId()).add(a.getEmployeeId()));

        // this map will control the employees already assigned to shifts for performance reasons
        Map<String, List<Shift>> shiftsByEmployee = employees.stream().collect(Collectors.toMap(Employee::getId, e -> new ArrayList<>()));
        existingAssignments.stream()
                .filter(a -> shiftsById.containsKey(a.getShiftId()))
                .forEach(a -> shiftsByEmployee.get(a.getEmployeeId()).add(shiftsById.get(a.getShiftId())));

        // Most understaffed shifts first
        List<Shift> prioritisedShifts = shifts.stream()
                .sorted(Comparator.comparingInt(s -> employeeIdsByShift.get(s.getId()).size() - s.getRequiredHeadcount()))
                .toList();

        List<Assignment> newAssignments = new ArrayList<>();

        for (Shift shift : prioritisedShifts) {
            Set<String> employeeIdsAlreadyAssigned = employeeIdsByShift.get(shift.getId());

            int headCountNeeded = shift.getRequiredHeadcount() - employeeIdsAlreadyAssigned.size();

            if (headCountNeeded <= 0) continue;

            List<Shift> remainingShifts = prioritisedShifts.stream()
                    .filter(s -> !s.getId().equals(shift.getId()))
                    .filter(s -> employeeIdsByShift.get(s.getId()).size() < s.getRequiredHeadcount())
                    .toList();

            // sorts candidates by how many of those remaining shifts each one is eligible for (ascending — fewest options first)
            List<Employee> candidates = employees.stream()
                    .filter(e -> !employeeIdsAlreadyAssigned.contains(e.getId()))
                    .filter(e -> this.assignmentAuditor.canAssign(e, shift, shiftsByEmployee.get(e.getId())))
                    .sorted(Comparator.comparingInt(e -> countEligibleShifts(e, remainingShifts, shiftsByEmployee)))
                    .toList();

            int toAssign = Math.min(headCountNeeded, candidates.size());

            for (int i = 0; i < toAssign; i++) {
                var employee = candidates.get(i);

                var assignment = Assignment.of(employee.getId(), shift.getId(), schedule.getId());
                newAssignments.add(assignment);

                employeeIdsByShift.get(shift.getId()).add(employee.getId());
                shiftsByEmployee.get(employee.getId()).add(shift);
            }
        }

        return newAssignments;
    }

    private int countEligibleShifts(Employee employee, List<Shift> shifts, Map<String, List<Shift>> shiftsByEmployee) {
        return (int) shifts.stream()
                .filter(s -> assignmentAuditor.canAssign(employee, s, shiftsByEmployee.get(employee.getId())))
                .count();
    }
}
