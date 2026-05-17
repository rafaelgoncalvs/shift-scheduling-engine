package com.sse.infra.config;

import com.sse.domain.scheduleautoassign.AssignmentAuditor;
import com.sse.domain.scheduleautoassign.ScheduleAutoAssigner;
import com.sse.domain.scheduleviolation.ScheduleAuditor;
import com.sse.domain.scheduleviolation.rules.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class RulesConfig {

    @Bean
    public ScheduleAuditor scheduleAuditor() {
        var scheduleRules = List.of(
                new NoOverlappingShiftsRule(),
                new MinimumRestPeriodRule(),
                new WeeklyHoursLimitRule(),
                new SkillMatchRule(),
                new AvailabilityMatchingRule(),
                new MinimumHeadcountRule()
        );
        return new ScheduleAuditor(scheduleRules);
    }

    @Bean
    public AssignmentAuditor assignmentAuditor() {
        var employeeRules = List.of(
                new NoOverlappingShiftsRule(),
                new MinimumRestPeriodRule(),
                new WeeklyHoursLimitRule(),
                new SkillMatchRule(),
                new AvailabilityMatchingRule()
        );
        return new AssignmentAuditor(employeeRules);
    }

    @Bean
    public ScheduleAutoAssigner scheduleAutoAssigner(AssignmentAuditor assignmentAuditor) {
        return new ScheduleAutoAssigner(assignmentAuditor);
    }
}
