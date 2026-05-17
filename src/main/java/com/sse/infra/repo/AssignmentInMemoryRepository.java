package com.sse.infra.repo;

import com.sse.domain.assignment.Assignment;
import com.sse.domain.assignment.AssignmentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AssignmentInMemoryRepository implements AssignmentRepository {

    private final Database database;

    public AssignmentInMemoryRepository(Database database) {
        this.database = database;
    }

    @Override
    public void deleteById(String id) {
        database.assignments.remove(id);
    }

    @Override
    public Optional<Assignment> findByScheduleIdAndEmployeeIdAndShiftId(String scheduleId, String employeeId, String shiftId) {
        return database.assignments.values().stream()
                .filter(a -> scheduleId.equals(a.getScheduleId())
                        && employeeId.equals(a.getEmployeeId())
                        && shiftId.equals(a.getShiftId()))
                .findFirst();
    }

    @Override
    public void insert(Assignment assignment) {
        var id = "assign-" + String.format("%03d", database.nextId(database.assignments));
        assignment.addId(id);
        database.assignments.put(assignment.getId(), assignment);
    }

    @Override
    public void insertAll(List<Assignment> assignments) {
        assignments.forEach(this::insert);
    }

    @Override
    public List<Assignment> listByScheduleId(String scheduleId) {
        return database.assignments.values().stream()
                .filter(a -> scheduleId.equals(a.getScheduleId()))
                .toList();
    }
}
