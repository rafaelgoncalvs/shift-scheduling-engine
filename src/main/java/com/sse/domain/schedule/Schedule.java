package com.sse.domain.schedule;

import com.sse.domain.shift.Shift;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Schedule {

    private String id;
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private List<Shift> shifts;

    public static Schedule of(String name, LocalDate startDate, LocalDate endDate, List<Shift> shifts) {
        return new Schedule(
                null,
                name,
                startDate,
                endDate,
                new ArrayList<>(shifts));
    }

    public Schedule(String id, String name, LocalDate startDate, LocalDate endDate, List<Shift> shifts) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.shifts = new ArrayList<>(shifts);
    }

    public void addId(String id) {
        this.id = id;
    }

    public void addShifts(List<Shift> shifts) {
        this.shifts = new ArrayList<>(shifts);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public List<Shift> getShifts() {
        return Collections.unmodifiableList(shifts);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Schedule other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
