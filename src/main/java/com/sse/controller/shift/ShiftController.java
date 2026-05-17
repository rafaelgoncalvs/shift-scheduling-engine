package com.sse.controller.shift;

import com.sse.domain.shift.Shift;
import com.sse.controller.errors.EntityNotFoundException;
import com.sse.domain.schedule.ScheduleRepository;
import com.sse.domain.shift.ShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/shifts")
public class ShiftController {

    private final ShiftRepository shiftRepository;
    private final ScheduleRepository scheduleRepository;

    public ShiftController(ShiftRepository shiftRepository, ScheduleRepository scheduleRepository) {
        this.shiftRepository = shiftRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @PostMapping
    public ResponseEntity<ShiftRes> create(@RequestBody ShiftReq req) {
        // TODO: add validation: @NotNull, @NotBlank, ...
        // TODO: trim fields
        var shift = Shift.of(
                req.startDatetime(),
                req.endDatetime(),
                req.location(),
                req.requiredHeadcount(),
                req.requiredSkills()
        );

        shiftRepository.insert(shift);

        return ResponseEntity.status(HttpStatus.CREATED).body(ShiftRes.from(shift));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShiftRes> get(@PathVariable String id) throws EntityNotFoundException {
        var shift = shiftRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Shift", id));

        return ResponseEntity.ok(ShiftRes.from(shift));
    }

    @GetMapping
    public ResponseEntity<List<ShiftRes>> list(@RequestParam String scheduleId) throws EntityNotFoundException {
        var schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new EntityNotFoundException("Schedule", scheduleId));

        List<ShiftRes> shifts = schedule.getShifts().stream().map(ShiftRes::from).toList();

        return ResponseEntity.ok(shifts);
    }
}
