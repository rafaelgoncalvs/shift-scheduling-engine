package com.sse.domain.scheduleviolation.rules;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.sse.domain.scheduleviolation.rules.RuleTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

class MinimumHeadcountRuleTest {

    @Nested
    class ShouldReturnViolationsWhen {

        @Test
        void shiftHasNoAssignments() {
            var violations = new MinimumHeadcountRule().evaluate(shift("s1", 1), List.of());

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("UNDERSTAFFED");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.WARNING);
                        assertThat(v.message()).isEqualTo("Shift s1 requires 1 employees but only 0 are assigned");
                        assertThat(v.affectedEmployeeId()).isNull();
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void shiftHasFewerAssignmentsThanRequired() {
            var violations = new MinimumHeadcountRule().evaluate(
                    shift("s1", 2),
                    List.of(assignment("a1", "emp-1", "s1"))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("UNDERSTAFFED");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.WARNING);
                        assertThat(v.message()).isEqualTo("Shift s1 requires 2 employees but only 1 are assigned");
                        assertThat(v.affectedEmployeeId()).isNull();
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }
    }

    @Nested
    class ShouldReturnNoViolationWhen {

        @Test
        void shiftHasExactlyRequiredHeadcount() {
            var violations = new MinimumHeadcountRule().evaluate(
                    shift("s1", 2),
                    List.of(
                            assignment("a1", "emp-1", "s1"),
                            assignment("a2", "emp-2", "s1"))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void shiftHasMoreThanRequiredHeadcount() {
            var violations = new MinimumHeadcountRule().evaluate(
                    shift("s1", 2),
                    List.of(
                            assignment("a1", "emp-1", "s1"),
                            assignment("a2", "emp-2", "s1"),
                            assignment("a3", "emp-3", "s1")
                    )
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void noAssignments() {
            var violations = new MinimumHeadcountRule().evaluate(shift("s1", 0), List.of());

            assertThat(violations).isEmpty();
        }

        @Test
        void nullShift() {
            var violations = new MinimumHeadcountRule().evaluate(null, List.of());

            assertThat(violations).isEmpty();
        }

        @Test
        void nullAssignments() {
            var violations = new MinimumHeadcountRule().evaluate(shift("s1", 1), null);

            assertThat(violations).isEmpty();
        }
    }
}
