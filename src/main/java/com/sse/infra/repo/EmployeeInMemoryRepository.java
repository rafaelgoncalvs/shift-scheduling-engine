package com.sse.infra.repo;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.employee.EmailInUseException;
import com.sse.domain.employee.Employee;
import com.sse.domain.employee.EmployeeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EmployeeInMemoryRepository implements EmployeeRepository {

    private final Database database;

    public EmployeeInMemoryRepository(Database database) {
        this.database = database;
    }

    @Override
    public void insert(Employee employee) throws EmailInUseException {
        var isEmailInUse = database.employees.values().stream()
                .anyMatch(e -> e.getEmail().equals(employee.getEmail()));

        if (isEmailInUse) {
            throw new EmailInUseException(employee.getEmail());
        }

        var id = "emp-" + String.format("%02d", database.nextId(database.employees));
        employee.addId(id);
        database.employees.put(employee.getId(), employee);
    }

    @Override
    public Optional<Employee> findById(String id) {
        return Optional.ofNullable(database.employees.get(id));
    }

    @Override
    public List<Employee> listByScheduleId(String scheduleId) {
        return database.assignments.values().stream()
                .filter(a -> scheduleId.equals(a.getScheduleId()))
                .map(Assignment::getEmployeeId)
                .distinct()
                .map(database.employees::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> listCandidatesForSchedule(String scheduleId) {
        // In-memory: returning all employees for now.
        // SQL implementation could join on availability windows and shifts to find out the employees that match the shit start and end times
        return List.copyOf(database.employees.values());
    }
}
