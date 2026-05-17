package com.sse.infra.repo;

import com.sse.domain.shift.Shift;
import com.sse.domain.shift.ShiftRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ShiftInMemoryRepository implements ShiftRepository {

    private final Database database;

    public ShiftInMemoryRepository(Database database) {
        this.database = database;
    }

    @Override
    public Optional<Shift> findById(String id) {
        return Optional.ofNullable(database.shifts.get(id));
    }

    @Override
    public List<Shift> findByEmployeeId(String employeeId) {
        return database.assignments.values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()))
                .map(a -> database.shifts.get(a.getShiftId()))
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Shift> findByEmployeeIdWithinPeriod(String employeeId, LocalDateTime from, LocalDateTime to) {
        return database.assignments.values().stream()
                .filter(a -> employeeId.equals(a.getEmployeeId()))
                .map(a -> database.shifts.get(a.getShiftId()))
                .filter(Objects::nonNull)
                .filter(shift -> !shift.getStartDatetime().isBefore(from) && shift.getStartDatetime().isBefore(to))
                .toList();
    }

    @Override
    public void insert(Shift shift) {
        var id = "shf-" + String.format("%02d", database.nextId(database.shifts));
        shift.addId(id);
        database.shifts.put(shift.getId(), shift);
    }
}
