package com.sse.domain.assignment;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository {
    List<Assignment> listByScheduleId(String scheduleId);
    Optional<Assignment> findByScheduleIdAndEmployeeIdAndShiftId(String scheduleId, String employeeId, String shiftId);
    void deleteById(String id);
    void insert(Assignment assignment);
    void insertAll(List<Assignment> assignments);
}
