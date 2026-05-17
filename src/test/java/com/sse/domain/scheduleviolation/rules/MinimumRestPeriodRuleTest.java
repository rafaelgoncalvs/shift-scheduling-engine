package com.sse.domain.scheduleviolation.rules;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.sse.domain.scheduleviolation.rules.RuleTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

class MinimumRestPeriodRuleTest {

    @Nested
    class ShouldReturnViolationsWhen {

        @Test
        void restPeriodIsShorterThanElevenHours() {
            // A ends Mon 14:00, B starts Tue 00:00 → 10h rest (1h short of minimum)
            var violations = new MinimumRestPeriodRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", TUE_00, TUE_09))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("REST_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 has less than 11 hours rest before shift s2");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void zeroRest() {
            // ends Mon 14:00, next starts Mon 14:00 → 0h rest
            var violations = new MinimumRestPeriodRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", MON_14, TUE_01))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("REST_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 has less than 11 hours rest before shift s2");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void twoShiftsAtTheSameTime() {
            var violations = new MinimumRestPeriodRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", MON_06, MON_14))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("REST_VIOLATION");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-1 has less than 11 hours rest before shift s2");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2");
                    });
        }

        @Test
        void threeConsecutiveShiftsEachWithInsufficientRestProducesTwoViolations() {
            // A ends Mon 14:00, B starts Mon 17:00 → 3h rest
            // B ends Tue 01:00, C starts Tue 09:00 → 8h rest
            var violations = new MinimumRestPeriodRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", MON_17, TUE_01), shift("s3", TUE_09, TUE_17))
            );

            assertThat(violations).hasSize(2);
            assertThat(violations).anySatisfy(v -> assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s1", "s2"));
            assertThat(violations).anySatisfy(v -> assertThat(v.affectedShiftIds()).containsExactlyInAnyOrder("s2", "s3"));
        }
    }

    @Nested
    class ShouldReturnNoViolationWhen {

        @Test
        void restPeriodIsExactlyElevenHours() {
            // ends Mon 14:00, next starts Tue 01:00 → exactly 11h
            var violations = new MinimumRestPeriodRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", TUE_01, TUE_09))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void restPeriodIsMoreThanElevenHours() {
            // ends Mon 14:00, next starts Tue 06:00 → 16h rest
            var violations = new MinimumRestPeriodRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14), shift("s2", TUE_06, TUE_14))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void singleShift() {
            var violations = new MinimumRestPeriodRule().evaluate(
                    employee("emp-1"),
                    List.of(shift("s1", MON_06, MON_14))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void noShifts() {
            var violations = new MinimumRestPeriodRule().evaluate(employee("emp-1"), List.of());

            assertThat(violations).isEmpty();
        }

        @Test
        void nullEmployee() {
            var violations = new MinimumRestPeriodRule().evaluate(null, List.of(shift("s1", MON_06, MON_14)));

            assertThat(violations).isEmpty();
        }

        @Test
        void nullShifts() {
            var violations = new MinimumRestPeriodRule().evaluate(employee("emp-1"), null);

            assertThat(violations).isEmpty();
        }
    }
}
