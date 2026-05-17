package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityMatchingRule implements EmployeeRule {

    private static final String RULE_TYPE = "AVAILABILITY_VIOLATION";

    private record DaySegment(DayOfWeek day, int startMinutes, int endMinutes) {}

    @Override
    public List<RuleViolationResult> evaluate(Employee employee, List<Shift> employeeShifts) {
        if (employee == null) return List.of();
        if (employeeShifts == null || employeeShifts.isEmpty()) return List.of();

        var violations = new ArrayList<RuleViolationResult>();

        for (var shift : employeeShifts) {
            if (isEmployeeAvailable(employee, shift)) continue;

            violations.add(new RuleViolationResult(
                    RULE_TYPE,
                    RuleSeverity.ERROR,
                    "%s is not available during shift %s".formatted(employee.getName(), shift.getId()),
                    employee.getId(),
                    List.of(shift.getId())
            ));
        }

        return violations;
    }

    private boolean isEmployeeAvailable(Employee employee, Shift shift) {
        return splitIntoDaySegments(shift).stream()
                .allMatch(segment -> isCoveredByAvailability(employee, segment));
    }

    private List<DaySegment> splitIntoDaySegments(Shift shift) {
        var segments = new ArrayList<DaySegment>();
        var cursor = shift.getStartDatetime();
        var shiftEnd = shift.getEndDatetime();

        while (cursor.toLocalDate().isBefore(shiftEnd.toLocalDate())) {
            segments.add(new DaySegment(cursor.getDayOfWeek(), startToMinutes(cursor.toLocalTime()), 24 * 60));
            cursor = cursor.toLocalDate().plusDays(1).atStartOfDay();
        }

        if (cursor.isBefore(shiftEnd)) {
            segments.add(new DaySegment(cursor.getDayOfWeek(), startToMinutes(cursor.toLocalTime()), endToMinutes(shiftEnd.toLocalTime())));
        }

        return segments;
    }

    private boolean isCoveredByAvailability(Employee employee, DaySegment segment) {
        return employee.getAvailabilityWindows().stream()
                .filter(w -> w.dayOfWeek() == segment.day())
                .anyMatch(w -> startToMinutes(w.startTime()) <= segment.startMinutes()
                            && endToMinutes(w.endTime()) >= segment.endMinutes());
    }

    private static int startToMinutes(LocalTime time) {
        return time.toSecondOfDay() / 60;
    }

    private static int endToMinutes(LocalTime time) {
        return time.equals(LocalTime.MIDNIGHT) ? 24 * 60 : time.toSecondOfDay() / 60;
    }
}
