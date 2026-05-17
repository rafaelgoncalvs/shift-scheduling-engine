package com.sse.domain.scheduleviolation.rules;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.employee.AvailabilityWindow;
import com.sse.domain.employee.ContractType;
import com.sse.domain.employee.Employee;
import com.sse.domain.shift.Shift;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

class RuleTestFixtures {

    // Week 1: 2026-03-30 (Monday)
    static final LocalDateTime MON_05 = LocalDateTime.of(2026, 3, 30,  5, 0);
    static final LocalDateTime MON_06 = LocalDateTime.of(2026, 3, 30,  6, 0);
    static final LocalDateTime MON_10 = LocalDateTime.of(2026, 3, 30, 10, 0);
    static final LocalDateTime MON_14 = LocalDateTime.of(2026, 3, 30, 14, 0);
    static final LocalDateTime MON_17 = LocalDateTime.of(2026, 3, 30, 17, 0);
    static final LocalDateTime MON_18 = LocalDateTime.of(2026, 3, 30, 18, 0);
    static final LocalDateTime MON_22 = LocalDateTime.of(2026, 3, 30, 22, 0);
    static final LocalDateTime MON_23 = LocalDateTime.of(2026, 3, 30, 23, 0);
    static final LocalDateTime TUE_00 = LocalDateTime.of(2026, 3, 31,  0, 0);
    static final LocalDateTime TUE_01 = LocalDateTime.of(2026, 3, 31,  1, 0);
    static final LocalDateTime TUE_02 = LocalDateTime.of(2026, 3, 31,  2, 0);
    static final LocalDateTime TUE_06 = LocalDateTime.of(2026, 3, 31,  6, 0);
    static final LocalDateTime TUE_09 = LocalDateTime.of(2026, 3, 31,  9, 0);
    static final LocalDateTime TUE_10 = LocalDateTime.of(2026, 3, 31, 10, 0);
    static final LocalDateTime TUE_14 = LocalDateTime.of(2026, 3, 31, 14, 0);
    static final LocalDateTime TUE_17 = LocalDateTime.of(2026, 3, 31, 17, 0);
    static final LocalDateTime WED_06 = LocalDateTime.of(2026, 4,  1,  6, 0);
    static final LocalDateTime WED_14 = LocalDateTime.of(2026, 4,  1, 14, 0);
    static final LocalDateTime THU_06 = LocalDateTime.of(2026, 4,  2,  6, 0);
    static final LocalDateTime THU_14 = LocalDateTime.of(2026, 4,  2, 14, 0);
    static final LocalDateTime FRI_06 = LocalDateTime.of(2026, 4,  3,  6, 0);
    static final LocalDateTime FRI_14 = LocalDateTime.of(2026, 4,  3, 14, 0);
    static final LocalDateTime SAT_06 = LocalDateTime.of(2026, 4,  4,  6, 0);
    static final LocalDateTime SAT_14 = LocalDateTime.of(2026, 4,  4, 14, 0);

    // Week 2: 2026-04-06 (Monday)
    static final LocalDateTime MON2_02 = LocalDateTime.of(2026, 4,  6,  2, 0);
    static final LocalDateTime MON2_06 = LocalDateTime.of(2026, 4,  6,  6, 0);
    static final LocalDateTime MON2_14 = LocalDateTime.of(2026, 4,  6, 14, 0);
    static final LocalDateTime TUE2_06 = LocalDateTime.of(2026, 4,  7,  6, 0);
    static final LocalDateTime TUE2_14 = LocalDateTime.of(2026, 4,  7, 14, 0);
    static final LocalDateTime WED2_06 = LocalDateTime.of(2026, 4,  8,  6, 0);
    static final LocalDateTime WED2_14 = LocalDateTime.of(2026, 4,  8, 14, 0);
    static final LocalDateTime THU2_06 = LocalDateTime.of(2026, 4,  9,  6, 0);
    static final LocalDateTime THU2_14 = LocalDateTime.of(2026, 4,  9, 14, 0);
    static final LocalDateTime FRI2_06 = LocalDateTime.of(2026, 4, 10,  6, 0);
    static final LocalDateTime FRI2_14 = LocalDateTime.of(2026, 4, 10, 14, 0);
    static final LocalDateTime SAT2_06 = LocalDateTime.of(2026, 4, 11,  6, 0);
    static final LocalDateTime SAT2_14 = LocalDateTime.of(2026, 4, 11, 14, 0);

    // LocalTime constants for availability windows
    static final LocalTime T00 = LocalTime.of( 0, 0);
    static final LocalTime T06 = LocalTime.of( 6, 0);
    static final LocalTime T08 = LocalTime.of( 8, 0);
    static final LocalTime T14 = LocalTime.of(14, 0);
    static final LocalTime T22 = LocalTime.of(22, 0);
    static final LocalTime T23 = LocalTime.of(23, 0);

    static Shift shift(String id, LocalDateTime start, LocalDateTime end) {
        return new Shift(id, start, end, "Location", 1, List.of());
    }

    static Shift shift(String id, int requiredHeadcount) {
        return new Shift(id, MON_06, MON_14, "Location", requiredHeadcount, List.of());
    }

    static Shift shift(String id, List<String> requiredSkills) {
        return new Shift(id, MON_06, MON_14, "Location", 1, requiredSkills);
    }

    static Employee employee(String id) {
        return new Employee(id, id, "email@test.com", ContractType.FULL_TIME, 40, List.of(), List.of());
    }

    static Employee employee(String id, int maxWeeklyHours) {
        return new Employee(id, id, "email@test.com", ContractType.FULL_TIME, maxWeeklyHours, List.of(), List.of());
    }

    static Employee employeeWithSkills(String id, List<String> skills) {
        return new Employee(id, "emp-01", "email@test.com", ContractType.FULL_TIME, 40, skills, List.of());
    }

    static Employee employeeWithWindows(String id, List<AvailabilityWindow> windows) {
        return new Employee(id, id, "email@test.com", ContractType.FULL_TIME, 40, List.of(), windows);
    }

    static AvailabilityWindow window(DayOfWeek day, LocalTime start, LocalTime end) {
        return new AvailabilityWindow(day, start, end);
    }

    static Assignment assignment(String id, String employeeId, String shiftId) {
        return new Assignment(id, employeeId, shiftId, "sched-1");
    }
}
