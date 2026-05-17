package com.sse.domain.scheduleviolation.rules;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.sse.domain.scheduleviolation.rules.RuleTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

class NoOverlappingShiftsRuleTest {

    @Nested
    class ShouldReturnViolationsWhen {

        @Test
        void partialOverlap() {
            // A: [06:00 -------- 14:00]
            // B:          [10:00 -------- 18:00]
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", MON_10, MON_18))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("OVERLAP");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is assigned to overlapping shifts on 2026-03-30");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void shiftBContainsShiftA() {
            // A:    [10:00 -- 14:00]
            // B: [06:00 ----------- 18:00]
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_10, MON_14), shift("s2", MON_06, MON_18))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("OVERLAP");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is assigned to overlapping shifts on 2026-03-30");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void shiftAContainsShiftB() {
            // A: [06:00 ----------- 18:00]
            // B:    [10:00 -- 14:00]
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_18), shift("s2", MON_10, MON_14))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("OVERLAP");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is assigned to overlapping shifts on 2026-03-30");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void identicalWindows() {
            // A: [06:00 -------- 14:00]
            // B: [06:00 -------- 14:00]
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", MON_06, MON_14))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("OVERLAP");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is assigned to overlapping shifts on 2026-03-30");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void overnightShiftOverlappingNextMorning() {
            // A: Mon 22:00 -------- Tue 06:00  (overnight)
            // B:           Tue 02:00 -------- Tue 10:00
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_22, TUE_06), shift("s2", TUE_02, TUE_10))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("OVERLAP");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 is assigned to overlapping shifts on 2026-03-30");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void threeShiftsWithTwoOverlapsReturnsTwoViolations() {
            // A: [06:00 -------- 14:00]
            // B:          [10:00 -------- 18:00]  overlaps A
            // C:                 [14:00 -------- 22:00]  overlaps B, back-to-back with A
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", MON_10, MON_18), shift("s3", MON_14, MON_22))
            );

            assertThat(violations).hasSize(2);
            assertThat(violations).anySatisfy(v -> assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2"));
            assertThat(violations).anySatisfy(v -> assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s2", "s3"));
        }
    }

    @Nested
    class ShouldReturnNoViolationWhen {

        @Test
        void singleShift() {
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void twoEmployeesEachAssignedToOneOverlappingShift() {
            // Each employee individually has no overlap — cross-employee overlap is not a violation
            assertThat(new NoOverlappingShiftsRule().evaluate(employee("emp-1"), List.of(shift("s1", MON_06, MON_14)))).isEmpty();
            assertThat(new NoOverlappingShiftsRule().evaluate(employee("emp-2"), List.of(shift("s2", MON_06, MON_14)))).isEmpty();
        }

        @Test
        void backToBackShiftsForSameEmployee() {
            // A ends exactly when B starts — boundary must not be treated as overlap
            // A: [06:00 -------- 14:00]
            // B:                 [14:00 -------- 22:00]
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", MON_14, MON_22))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void shiftsWithClearGapForSameEmployee() {
            // A: [06:00 -- 10:00]
            // B:                    [14:00 -- 22:00]
            var violations = new NoOverlappingShiftsRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_10), shift("s2", MON_14, MON_22))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void noShifts() {
            var violations = new NoOverlappingShiftsRule().evaluate(employee("emp-1"), List.of());

            assertThat(violations).isEmpty();
        }

        @Test
        void nullEmployee() {
            var violations = new NoOverlappingShiftsRule().evaluate(null, List.of(shift("s1", MON_06, MON_14)));

            assertThat(violations).isEmpty();
        }

        @Test
        void nullShifts() {
            var violations = new NoOverlappingShiftsRule().evaluate(employee("emp-1"), null);

            assertThat(violations).isEmpty();
        }
    }
}
