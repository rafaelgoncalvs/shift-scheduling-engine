package com.sse.controller.shift;

import java.time.LocalDateTime;
import java.util.List;

public record ShiftReq(
        LocalDateTime startDatetime,
        LocalDateTime endDatetime,
        String location,
        int requiredHeadcount,
        List<String> requiredSkills
) {}
