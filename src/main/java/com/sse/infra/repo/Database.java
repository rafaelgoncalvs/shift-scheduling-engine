package com.sse.infra.repo;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.employee.AvailabilityWindow;
import com.sse.domain.employee.ContractType;
import com.sse.domain.employee.Employee;
import com.sse.domain.schedule.Schedule;
import com.sse.domain.shift.Shift;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class Database {

    public final Map<String, Employee> employees = new HashMap<>();
    public final Map<String, Shift> shifts = new HashMap<>();
    public final Map<String, Schedule> schedules = new HashMap<>();
    public final Map<String, Assignment> assignments = new HashMap<>();

    @PostConstruct
    void seed() {
        var availability = List.of(
                new AvailabilityWindow(DayOfWeek.MONDAY,    LocalTime.of(6, 0), LocalTime.of(22, 0)),
                new AvailabilityWindow(DayOfWeek.TUESDAY,   LocalTime.of(6, 0), LocalTime.of(22, 0)),
                new AvailabilityWindow(DayOfWeek.WEDNESDAY, LocalTime.of(6, 0), LocalTime.of(22, 0)),
                new AvailabilityWindow(DayOfWeek.THURSDAY,  LocalTime.of(6, 0), LocalTime.of(22, 0)),
                new AvailabilityWindow(DayOfWeek.FRIDAY,    LocalTime.of(6, 0), LocalTime.of(22, 0))
        );

        employees.put("emp-01", new Employee("emp-01", "Alice Johnson", "alice.johnson@sse.com", ContractType.FULL_TIME, 40, List.of("SUPERVISOR", "FIRST_AID"), availability));
        employees.put("emp-02", new Employee("emp-02", "Bob Smith", "bob.smith@sse.com", ContractType.FULL_TIME, 40, List.of("FORKLIFT_CERTIFIED"), availability));
        employees.put("emp-03", new Employee("emp-03", "Carol White", "carol.white@sse.com", ContractType.PART_TIME, 20, List.of("FIRST_AID"), availability));
        employees.put("emp-04", new Employee("emp-04", "David Brown", "david.brown@sse.com", ContractType.FULL_TIME, 40, List.of("FORKLIFT_CERTIFIED", "SUPERVISOR"), availability));
        employees.put("emp-05", new Employee("emp-05", "Eva Martinez", "eva.martinez@sse.com", ContractType.PART_TIME, 20, List.of("FIRST_AID", "FORKLIFT_CERTIFIED"), availability));

        shifts.put("shf-01", new Shift("shf-01", LocalDateTime.of(2026, 3, 30,  6,  0), LocalDateTime.of(2026, 3, 30, 14,  0), "Warehouse A", 2, List.of("FORKLIFT_CERTIFIED")));
        shifts.put("shf-02", new Shift("shf-02", LocalDateTime.of(2026, 3, 30, 14,  0), LocalDateTime.of(2026, 3, 30, 22,  0), "Warehouse A", 2, List.of("FORKLIFT_CERTIFIED")));
        shifts.put("shf-03", new Shift("shf-03", LocalDateTime.of(2026, 3, 30,  8,  0), LocalDateTime.of(2026, 3, 30, 16,  0), "Office",      1, List.of("SUPERVISOR")));
        shifts.put("shf-04", new Shift("shf-04", LocalDateTime.of(2026, 3, 31,  6,  0), LocalDateTime.of(2026, 3, 31, 14,  0), "Warehouse A", 1, List.of("FORKLIFT_CERTIFIED")));
        shifts.put("shf-05", new Shift("shf-05", LocalDateTime.of(2026, 3, 31, 22,  0), LocalDateTime.of(2026, 4,  1,  6,  0), "Warehouse B", 2, List.of("FIRST_AID")));
    }

    public int nextId(Map<String, ?> entities) {
        return entities.size() + 1;
    }
}
