package com.sse.controller.schedule;

import com.sse.controller.shift.ShiftReq;

import java.time.LocalDate;
import java.util.List;

public record ScheduleReq(
        String name,
        LocalDate startDate,
        LocalDate endDate,
        List<ShiftReq> shifts
) {}
