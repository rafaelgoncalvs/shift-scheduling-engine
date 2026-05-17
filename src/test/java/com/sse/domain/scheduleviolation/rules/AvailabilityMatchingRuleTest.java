package com.sse.domain.scheduleviolation.rules;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static com.sse.domain.scheduleviolation.rules.RuleTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

class AvailabilityMatchingRuleTest {

    @Nested
    class ShouldReturnViolationsWhen {

        @Test
        void shiftStartsBeforeEmployeeWindowOpens() {
            // shift: Mon 05:00-14:00
            // employee window: Mon 06:00-22:00
            var shift = shift("s1", MON_05, MON_14);
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is not available during shift s1");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void shiftEndsAfterEmployeeWindowCloses() {
            // shift: Mon 06:00-23:00
            // employee window: Mon 06:00-22:00
            var shift = shift("s1", MON_06, MON_23);
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is not available during shift s1");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void shiftIsOnDayWithNoEmployeeAvailabilityWindow() {
            // shift: Saturday
            // employee window: Mon only
            var shift = shift("s1", SAT_06, SAT_14);
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is not available during shift s1");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void dayTimeEmployeeCannotWorkOvernightShift() {
            // shift: Mon 14:00 - Tue 06:00
            // employee window: Mon 06:00-22:00, Tue 06:00-22:00
            var shift = shift("s1", MON_14, TUE_06);
            var employee = employeeWithWindows("emp-1", List.of(
                    window(DayOfWeek.MONDAY, T06, T22),
                    window(DayOfWeek.TUESDAY, T06, T22)
            ));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is not available during shift s1");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void employeeDoesNotCoverFullOvernightShift() {
            // shift: Mon 22:00 - Tue 06:00
            // employee windows: Mon 14:00-23:00 (does not reach midnight), Tue 00:00-08:00
            var shift = shift("s1", MON_22, TUE_06);
            var employee = employeeWithWindows("emp-1", List.of(
                    window(DayOfWeek.MONDAY, T14, T23),
                    window(DayOfWeek.TUESDAY, T00, T08)
            ));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is not available during shift s1");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void secondDayNotCoveredInOvernightShift() {
            // shift: Mon 22:00 - Tue 06:00
            // employee windows: Mon 14:00-00:00 (Monday covered), Tue 08:00-22:00 (starts after shift ends)
            var shift = shift("s1", MON_22, TUE_06);
            var employee = employeeWithWindows("emp-1", List.of(
                    window(DayOfWeek.MONDAY, T14, T00),
                    window(DayOfWeek.TUESDAY, T08, T22)
            ));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is not available during shift s1");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void middleDayMissingInThreeDayShift() {
            // shift: Mon 22:00 - Wed 06:00
            // employee windows: Mon 14:00-00:00, Wed 00:00-08:00 (no Tuesday window)
            var shift = shift("s1", MON_22, WED_06);
            var employee = employeeWithWindows("emp-1", List.of(
                    window(DayOfWeek.MONDAY, T14, T00),
                    window(DayOfWeek.WEDNESDAY, T00, T08)
            ));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is not available during shift s1");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void onlyOneOfMultipleShiftsViolates() {
            // shift s1: Mon 06:00-14:00 (covered), shift s2: Sat 06:00-14:00 (no Saturday window)
            var s1 = shift("s1", MON_06, MON_14);
            var s2 = shift("s2", SAT_06, SAT_14);
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(s1, s2));

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("AVAILABILITY_VIOLATION");
                        assertThat(v.affectedShiftIds()).containsExactly("s2");
                    });
        }
    }

    @Nested
    class ShouldReturnNoViolationWhen {

        @Test
        void shiftStartsExactlyAtEmployeeWindowStart() {
            // shift: Mon 06:00-14:00
            // employee window: Mon 06:00-22:00
            var shift = shift("s1", MON_06, MON_14);
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations).isEmpty();
        }

        @Test
        void shiftEndsExactlyAtEmployeeWindowEnd() {
            // shift: Mon 14:00-22:00
            // employee window: Mon 06:00-22:00
            var shift = shift("s1", MON_14, MON_22);
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations).isEmpty();
        }

        @Test
        void availabilityForTwoOvernightShifts() {
            // shift: Mon 22:00 - Tue 06:00
            // employee windows: Mon 14:00-00:00, Tue 00:00-08:00
            var shift = shift("s1", MON_22, TUE_06);
            var employee = employeeWithWindows("emp-1", List.of(
                    window(DayOfWeek.MONDAY, T14, T00),
                    window(DayOfWeek.TUESDAY, T00, T08)
            ));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations).isEmpty();
        }

        @Test
        void availabilityForThreeOvernightShiftsAreCovered() {
            // shift: Mon 22:00 - Wed 06:00
            // employee windows: Mon 14:00-00:00, Tue 00:00-00:00, Wed 00:00-08:00
            var shift = shift("s1", MON_22, WED_06);
            var employee = employeeWithWindows("emp-1", List.of(
                    window(DayOfWeek.MONDAY, T14, T00),
                    window(DayOfWeek.TUESDAY, T00, T00),
                    window(DayOfWeek.WEDNESDAY, T00, T08)
            ));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(shift));

            assertThat(violations).isEmpty();
        }

        @Test
        void multipleShiftsAllCovered() {
            // shift s1: Mon 06:00-14:00
            // shift s2: Sat 06:00-14:00
            // employee windows: Mon 06:00-22:00, Sat 06:00-22:00
            var s1 = shift("s1", MON_06, MON_14);
            var s2 = shift("s2", SAT_06, SAT_14);
            var employee = employeeWithWindows("emp-1", List.of(
                    window(DayOfWeek.MONDAY, T06, T22),
                    window(DayOfWeek.SATURDAY, T06, T22)
            ));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of(s1, s2));

            assertThat(violations).isEmpty();
        }

        @Test
        void noShifts() {
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, List.of());

            assertThat(violations).isEmpty();
        }

        @Test
        void nullEmployee() {
            var shift = shift("s1", MON_06, MON_14);

            var violations = new AvailabilityMatchingRule().evaluate(null, List.of(shift));

            assertThat(violations).isEmpty();
        }

        @Test
        void nullShifts() {
            var employee = employeeWithWindows("emp-1", List.of(window(DayOfWeek.MONDAY, T06, T22)));

            var violations = new AvailabilityMatchingRule().evaluate(employee, null);

            assertThat(violations).isEmpty();
        }
    }
}
