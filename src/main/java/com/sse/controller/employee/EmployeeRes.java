package com.sse.controller.employee;

import com.sse.domain.employee.ContractType;
import com.sse.domain.employee.Employee;

import java.util.List;

public record EmployeeRes(
        String id,
        String name,
        String email,
        ContractType contractType,
        int maxWeeklyHours,
        List<String> skills,
        List<AvailabilityWindowDto> availabilityWindows
) {
    public static EmployeeRes from(Employee employee) {
        return new EmployeeRes(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getContractType(),
                employee.getMaxWeeklyHours(),
                employee.getSkills(),
                employee.getAvailabilityWindows().stream()
                        .map(AvailabilityWindowDto::from)
                        .toList()
        );
    }
}
