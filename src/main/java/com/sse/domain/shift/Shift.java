package com.sse.domain.shift;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Shift {

    private String id;
    private final LocalDateTime startDatetime;
    private final LocalDateTime endDatetime;
    private final String location;
    private final int requiredHeadcount;
    private final List<String> requiredSkills;
    private String scheduleId;

    public static Shift of(
            LocalDateTime startDatetime,
            LocalDateTime endDatetime,
            String location,
            int requiredHeadcount,
            List<String> requiredSkills) {

        return new Shift(
                null,
                startDatetime,
                endDatetime,
                location,
                requiredHeadcount,
                List.copyOf(requiredSkills));
    }

    public Shift(
            String id,
            LocalDateTime startDatetime,
            LocalDateTime endDatetime,
            String location,
            int requiredHeadcount,
            List<String> requiredSkills) {
        this.id = id;
        this.startDatetime = startDatetime;
        this.endDatetime = endDatetime;
        this.location = location;
        this.requiredHeadcount = requiredHeadcount;
        this.requiredSkills = List.copyOf(requiredSkills);
    }

    public void addId(String id) {
        this.id = id;
    }

    public void addScheduleId(String id) {
        this.scheduleId = id;
    }

    public boolean overlaps(Shift other) {
        return startDatetime.isBefore(other.endDatetime) && other.startDatetime.isBefore(endDatetime);
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getStartDatetime() {
        return startDatetime;
    }

    public LocalDateTime getEndDatetime() {
        return endDatetime;
    }

    public String getLocation() {
        return location;
    }

    public int getRequiredHeadcount() {
        return requiredHeadcount;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Shift other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
