package com.sse.domain.employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {
    void insert(Employee employee) throws EmailInUseException;
    Optional<Employee> findById(String id);
    List<Employee> listByScheduleId(String scheduleId);
    List<Employee> listCandidatesForSchedule(String scheduleId);
}
