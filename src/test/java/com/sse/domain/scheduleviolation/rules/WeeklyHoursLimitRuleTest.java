package com.sse.domain.scheduleviolation.rules;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.sse.domain.scheduleviolation.rules.RuleTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

class WeeklyHoursLimitRuleTest {

    @Nested
    class ShouldReturnViolationsWhen {

        @Test
        void employeeExceedsWeeklyHoursLimit() {
            // 6 shifts × 8h = 48h in one window, max 40h
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 40),
                    List.of(
                            shift("s1", MON_06, MON_14),
                            shift("s2", TUE_06, TUE_14),
                            shift("s3", WED_06, WED_14),
                            shift("s4", THU_06, THU_14),
                            shift("s5", FRI_06, FRI_14),
                            shift("s6", SAT_06, SAT_14)
                    )
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("WEEKLY_HOURS_EXCEEDED");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 exceeds 40 weekly hours in the 7-day window starting 2026-03-30");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2", "s3", "s4", "s5", "s6");
                    });
        }

        @Test
        void partTimeEmployeeExceedsTheirLowerLimit() {
            // 3 shifts × 8h = 24h in one window, max 20h
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 20),
                    List.of(
                            shift("s1", MON_06, MON_14),
                            shift("s2", TUE_06, TUE_14),
                            shift("s3", WED_06, WED_14)
                    )
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("WEEKLY_HOURS_EXCEEDED");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 exceeds 20 weekly hours in the 7-day window starting 2026-03-30");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2", "s3");
                    });
        }

        @Test
        void singleShiftAloneExceedsLimit() {
            // 1 shift × 8h, max 6h
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 6),
                    List.of(shift("s1", MON_06, MON_14))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("WEEKLY_HOURS_EXCEEDED");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void slidingWindowCatchesViolationNotAnchoredAtFirstShift() {
            // A+B+C in [Mon, Mon+7] = 24h → violation (limit 16h)
            // B+C+D in [Wed, Wed+7] = 24h → second distinct violation
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 16),
                    List.of(
                            shift("A", MON_06, MON_14),
                            shift("B", WED_06, WED_14),
                            shift("C", FRI_06, FRI_14),
                            shift("D", MON2_06, MON2_14)
                    )
            );

            assertThat(violations).hasSizeGreaterThanOrEqualTo(1);
            assertThat(violations).anySatisfy(v -> {
                assertThat(v.rule()).isEqualTo("WEEKLY_HOURS_EXCEEDED");
                assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("A", "B", "C");
            });
            assertThat(violations).anySatisfy(v -> {
                assertThat(v.rule()).isEqualTo("WEEKLY_HOURS_EXCEEDED");
                assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("B", "C", "D");
            });
        }

        @Test
        void twoWindowsEachExceedingLimitProducesTwoViolations() {
            // Week 1: 6 × 8h = 48h, week 2: 6 × 8h = 48h, both exceed 40h
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 40),
                    List.of(
                            shift("s1",  MON_06,  MON_14),
                            shift("s2",  TUE_06,  TUE_14),
                            shift("s3",  WED_06,  WED_14),
                            shift("s4",  THU_06,  THU_14),
                            shift("s5",  FRI_06,  FRI_14),
                            shift("s6",  SAT_06,  SAT_14),
                            shift("s7",  MON2_06, MON2_14),
                            shift("s8",  TUE2_06, TUE2_14),
                            shift("s9",  WED2_06, WED2_14),
                            shift("s10", THU2_06, THU2_14),
                            shift("s11", FRI2_06, FRI2_14),
                            shift("s12", SAT2_06, SAT2_14)
                    )
            );

            assertThat(violations).hasSizeGreaterThanOrEqualTo(2);
            assertThat(violations).anySatisfy(v ->
                    assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2", "s3", "s4", "s5", "s6"));
            assertThat(violations).anySatisfy(v ->
                    assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s7", "s8", "s9", "s10", "s11", "s12"));
        }
    }

    @Nested
    class ShouldReturnNoViolationWhen {

        @Test
        void totalHoursExactlyAtLimit() {
            // 5 shifts × 8h = 40h, max 40h — exactly at limit, not over
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 40),
                    List.of(
                            shift("s1", MON_06, MON_14),
                            shift("s2", TUE_06, TUE_14),
                            shift("s3", WED_06, WED_14),
                            shift("s4", THU_06, THU_14),
                            shift("s5", FRI_06, FRI_14)
                    )
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void shiftsInSeparateRollingWindowsEachUnderLimit() {
            // Week 1: 5 × 8h = 40h, Week 2: 5 × 8h = 40h
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 40),
                    List.of(
                            shift("s1",  MON_06,  MON_14),
                            shift("s2",  TUE_06,  TUE_14),
                            shift("s3",  WED_06,  WED_14),
                            shift("s4",  THU_06,  THU_14),
                            shift("s5",  FRI_06,  FRI_14),
                            shift("s6",  MON2_06, MON2_14),
                            shift("s7",  TUE2_06, TUE2_14),
                            shift("s8",  WED2_06, WED2_14),
                            shift("s9",  THU2_06, THU2_14),
                            shift("s10", FRI2_06, FRI2_14)
                    )
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void shiftPartiallyOutsideWindowIsClippedCorrectly() {
            // Window [Mon 06:00, Mon+7 06:00]:
            //   Shift A: fully inside (8h)
            //   Shift B: starts Mon+7 02:00, ends Mon+7 14:00 — only 4h overlaps the window
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 12),
                    List.of(shift("A", MON_06, MON_14), shift("B", MON2_02, MON2_14))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void employeeWithZeroMaxHoursHasNoViolations() {
            // max = 0 means no hours constraint — any number of shifts is allowed
            var violations = new WeeklyHoursLimitRule().evaluate(
                    employee("emp-1", 0),
                    List.of(
                            shift("s1", MON_06, MON_14),
                            shift("s2", TUE_06, TUE_14),
                            shift("s3", WED_06, WED_14),
                            shift("s4", THU_06, THU_14),
                            shift("s5", FRI_06, FRI_14),
                            shift("s6", SAT_06, SAT_14)
                    )
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void noShifts() {
            var violations = new WeeklyHoursLimitRule().evaluate(employee("emp-1", 40), List.of());

            assertThat(violations).isEmpty();
        }

        @Test
        void nullEmployee() {
            var violations = new WeeklyHoursLimitRule().evaluate(null, List.of(shift("s1", MON_06, MON_14)));

            assertThat(violations).isEmpty();
        }

        @Test
        void nullShifts() {
            var violations = new WeeklyHoursLimitRule().evaluate(employee("emp-1", 40), null);

            assertThat(violations).isEmpty();
        }
    }
}
