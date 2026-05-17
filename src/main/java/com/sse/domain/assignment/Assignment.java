package com.sse.domain.assignment;

import java.util.Objects;

public class Assignment {

    private String id;
    private final String employeeId;
    private final String shiftId;
    private final String scheduleId;

    public static Assignment of(String employeeId, String shiftId, String scheduleId) {
        return new Assignment(null, employeeId, shiftId, scheduleId);
    }

    public Assignment(String id, String employeeId, String shiftId, String scheduleId) {
        this.id = id;
        this.employeeId = employeeId;
        this.shiftId = shiftId;
        this.scheduleId = scheduleId;
    }

    public void addId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getShiftId() {
        return shiftId;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Assignment other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
