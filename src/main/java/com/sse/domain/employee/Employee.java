package com.sse.domain.employee;

import java.util.List;
import java.util.Objects;

public class Employee {

    private String id;
    private final String name;
    private final String email;
    private final ContractType contractType;
    private final int maxWeeklyHours;
    private final List<String> skills;
    private final List<AvailabilityWindow> availabilityWindows;

    public static Employee of(
            String name,
            String email,
            ContractType contractType,
            int maxWeeklyHours,
            List<String> skills,
            List<AvailabilityWindow> availabilityWindows) {

        return new Employee(
                null,
                name,
                email,
                contractType,
                maxWeeklyHours,
                skills,
                availabilityWindows);
    }

    public Employee(
            String id,
            String name,
            String email,
            ContractType contractType,
            int maxWeeklyHours,
            List<String> skills,
            List<AvailabilityWindow> availabilityWindows) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.contractType = contractType;
        this.maxWeeklyHours = maxWeeklyHours;
        this.skills = List.copyOf(skills);
        this.availabilityWindows = List.copyOf(availabilityWindows);
    }

    public void addId(String id) {
        this.id = id;
    }

    public List<String> missingSkillsFor(List<String> requiredSkills) {
        return requiredSkills.stream()
                .filter(s -> !skills.contains(s))
                .toList();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public ContractType getContractType() {
        return contractType;
    }

    public int getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<AvailabilityWindow> getAvailabilityWindows() {
        return availabilityWindows;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
