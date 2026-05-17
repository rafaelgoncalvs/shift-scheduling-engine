package com.sse.domain.shift;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShiftRepository {
    Optional<Shift> findById(String id);
    List<Shift> findByEmployeeId(String employeeId);
    List<Shift> findByEmployeeIdWithinPeriod(String employeeId, LocalDateTime from, LocalDateTime to);
    void insert(Shift shift);
}
