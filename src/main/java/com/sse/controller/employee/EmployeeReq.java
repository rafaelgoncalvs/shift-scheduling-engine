package com.sse.controller.employee;

import com.sse.domain.employee.ContractType;

import java.util.List;

public record EmployeeReq(
        String name,
        String email,
        ContractType contractType,
        int maxWeeklyHours,
        List<String> skills,
        List<AvailabilityWindowDto> availabilityWindows
) {}
