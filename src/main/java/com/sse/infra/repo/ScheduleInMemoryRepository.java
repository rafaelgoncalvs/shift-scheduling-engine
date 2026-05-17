package com.sse.infra.repo;

import com.sse.domain.schedule.Schedule;
import com.sse.domain.schedule.ScheduleRepository;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Repository
public class ScheduleInMemoryRepository implements ScheduleRepository {

    private final Database database;

    public ScheduleInMemoryRepository(Database database) {
        this.database = database;
    }

    @Override
    public Optional<Schedule> findById(String id) {
        var schedule = database.schedules.get(id);

        if (schedule == null) return Optional.empty();

        var shiftsFromScheduleId = database.shifts.values().stream()
                .filter(s -> id.equals(s.getScheduleId()));

        var shiftsFromAssignments = database.assignments.values().stream()
                .filter(a -> id.equals(a.getScheduleId()))
                .map(a -> database.shifts.get(a.getShiftId()))
                .filter(Objects::nonNull);

        var allShifts = Stream.concat(shiftsFromScheduleId, shiftsFromAssignments)
                .distinct()
                .toList();

        schedule.addShifts(allShifts);

        return Optional.of(schedule);
    }

    @Override
    public void insert(Schedule schedule) {
        var scheduleId = "sch-" + String.format("%03d", database.nextId(database.schedules));
        schedule.addId(scheduleId);

        schedule.getShifts().forEach(s -> {
            var shiftId = "shf-" + String.format("%02d", database.nextId(database.shifts));
            s.addId(shiftId);
            s.addScheduleId(scheduleId);
            database.shifts.put(s.getId(), s);
        });

        database.schedules.put(schedule.getId(), schedule);
    }
}
