package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class WeeklyHoursLimitRule implements EmployeeRule {

    private static final String RULE_TYPE = "WEEKLY_HOURS_EXCEEDED";
    private static final Duration ROLLING_WINDOW = Duration.ofHours(168);

    @Override
    public List<RuleViolationResult> evaluate(Employee employee, List<Shift> employeeShifts) {
        if (employee == null) return List.of();
        if (employeeShifts == null || employeeShifts.isEmpty()) return List.of();
        if (employee.getMaxWeeklyHours() == 0) return List.of();

        var shifts = employeeShifts.stream()
                .sorted(Comparator.comparing(Shift::getStartDatetime))
                .toList();

        var violations = new ArrayList<RuleViolationResult>();

        for (var boundary : getShiftsBoundaries(shifts)) {
            checkWindow(employee, shifts, boundary, boundary.plus(ROLLING_WINDOW)).ifPresent(violations::add);
        }

        return violations;
    }

    private Set<LocalDateTime> getShiftsBoundaries(List<Shift> shifts) {
        var boundaries = new LinkedHashSet<LocalDateTime>();

        for (var shift : shifts) {
            boundaries.add(shift.getStartDatetime());
            boundaries.add(shift.getEndDatetime());
        }

        return boundaries;
    }

    private Optional<RuleViolationResult> checkWindow(
            Employee employee,
            List<Shift> shifts,
            LocalDateTime windowStart,
            LocalDateTime windowEnd
    ) {
        var affectedShiftIds = new ArrayList<String>();
        long totalWindowMinutes = 0;

        for (var shift : shifts) {
            var overlapStart = shift.getStartDatetime().isAfter(windowStart) ? shift.getStartDatetime() : windowStart;
            var overlapEnd = shift.getEndDatetime().isBefore(windowEnd) ? shift.getEndDatetime() : windowEnd;

            if (!overlapStart.isBefore(overlapEnd)) continue;

            totalWindowMinutes += Duration.between(overlapStart, overlapEnd).toMinutes();
            affectedShiftIds.add(shift.getId());
        }

        if (totalWindowMinutes <= (long) employee.getMaxWeeklyHours() * 60) {
            return Optional.empty();
        }

        return Optional.of(new RuleViolationResult(
                RULE_TYPE,
                RuleSeverity.ERROR,
                "%s exceeds %d weekly hours in the 7-day window starting %s".formatted(employee.getName(), employee.getMaxWeeklyHours(), windowStart.toLocalDate()),
                employee.getId(),
                List.copyOf(affectedShiftIds)
        ));
    }
}
