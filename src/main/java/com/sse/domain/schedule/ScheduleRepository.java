package com.sse.domain.schedule;

import java.util.Optional;

public interface ScheduleRepository {
    Optional<Schedule> findById(String id);
    void insert(Schedule schedule);
}
