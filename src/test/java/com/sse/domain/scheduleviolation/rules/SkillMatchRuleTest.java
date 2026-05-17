package com.sse.domain.scheduleviolation.rules;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.sse.domain.scheduleviolation.rules.RuleTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

class SkillMatchRuleTest {

    @Nested
    class ShouldReturnViolationsWhen {

        @Test
        void employeeIsMissingOneRequiredSkill() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of("FIRST_AID")),
                    List.of(shift("s1", List.of("FORKLIFT_CERTIFIED")))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("SKILL_MISMATCH");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-01 lacks required skills for shift s1: FORKLIFT_CERTIFIED");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void employeeIsMissingAllRequiredSkills() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of()),
                    List.of(shift("s1", List.of("FORKLIFT_CERTIFIED", "FIRST_AID")))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("SKILL_MISMATCH");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-01 lacks required skills for shift s1: FORKLIFT_CERTIFIED, FIRST_AID");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void employeeIsMissingOneOfMultipleRequiredSkills() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of("FORKLIFT_CERTIFIED")),
                    List.of(shift("s1", List.of("FORKLIFT_CERTIFIED", "FIRST_AID")))
            );

            assertThat(violations)
                    .hasSize(1)
                    .first()
                    .satisfies(v -> {
                        assertThat(v.rule()).isEqualTo("SKILL_MISMATCH");
                        assertThat(v.severity()).isEqualTo(RuleSeverity.ERROR);
                        assertThat(v.message()).isEqualTo("emp-01 lacks required skills for shift s1: FIRST_AID");
                        assertThat(v.affectedEmployeeId()).isEqualTo("emp-1");
                        assertThat(v.affectedShiftIds()).containsExactly("s1");
                    });
        }

        @Test
        void employeeAssignedToTwoShiftsEachWithDifferentMissingSkillsProducesTwoViolations() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of()),
                    List.of(shift("s1", List.of("FORKLIFT_CERTIFIED")), shift("s2", List.of("SUPERVISOR")))
            );

            assertThat(violations).hasSize(2);
            assertThat(violations).anySatisfy(v -> assertThat(v.affectedShiftIds()).containsExactly("s1"));
            assertThat(violations).anySatisfy(v -> assertThat(v.affectedShiftIds()).containsExactly("s2"));
        }
    }

    @Nested
    class ShouldReturnNoViolationWhen {

        @Test
        void employeeHasRequiredSkill() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of("FORKLIFT_CERTIFIED")),
                    List.of(shift("s1", List.of("FORKLIFT_CERTIFIED")))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void employeeHasAllRequiredSkills() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of("FORKLIFT_CERTIFIED", "FIRST_AID")),
                    List.of(shift("s1", List.of("FORKLIFT_CERTIFIED", "FIRST_AID")))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void shiftHasNoRequiredSkills() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of()),
                    List.of(shift("s1", List.of()))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void employeeHasMoreSkillsThanRequired() {
            var violations = new SkillMatchRule().evaluate(
                    employeeWithSkills("emp-1", List.of("FORKLIFT_CERTIFIED", "FIRST_AID", "SUPERVISOR")),
                    List.of(shift("s1", List.of("FORKLIFT_CERTIFIED")))
            );

            assertThat(violations).isEmpty();
        }

        @Test
        void noShifts() {
            var violations = new SkillMatchRule().evaluate(employeeWithSkills("emp-1", List.of()), List.of());

            assertThat(violations).isEmpty();
        }

        @Test
        void nullEmployee() {
            var violations = new SkillMatchRule().evaluate(null, List.of(shift("s1", List.of("FORKLIFT_CERTIFIED"))));

            assertThat(violations).isEmpty();
        }

        @Test
        void nullShifts() {
            var violations = new SkillMatchRule().evaluate(employeeWithSkills("emp-1", List.of()), null);

            assertThat(violations).isEmpty();
        }
    }
}
