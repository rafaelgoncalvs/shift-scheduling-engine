package com.sse.controller.schedule;

import com.sse.controller.errors.ErrorRes;
import com.sse.controller.shift.ShiftReq;
import com.sse.domain.scheduleautoassign.ScheduleAutoAssigner;
import com.sse.domain.scheduleviolation.ScheduleAuditor;
import com.sse.domain.assignment.Assignment;
import com.sse.domain.schedule.Schedule;
import com.sse.domain.shift.Shift;
import com.sse.controller.errors.EntityNotFoundException;
import com.sse.domain.assignment.AssignmentRepository;
import com.sse.domain.employee.EmployeeRepository;
import com.sse.domain.schedule.ScheduleRepository;
import com.sse.domain.shift.ShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/schedules")
public class ScheduleController {

    private final ScheduleRepository scheduleRepository;
    private final AssignmentRepository assignmentRepository;
    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;
    private final ScheduleAuditor scheduleAuditor;
    private final ScheduleAutoAssigner scheduleAutoAssigner;

    public ScheduleController(
            ScheduleRepository scheduleRepository,
            AssignmentRepository assignmentRepository,
            EmployeeRepository employeeRepository,
            ShiftRepository shiftRepository,
            ScheduleAuditor scheduleAuditor,
            ScheduleAutoAssigner scheduleAutoAssigner) {
        this.scheduleRepository = scheduleRepository;
        this.assignmentRepository = assignmentRepository;
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
        this.scheduleAuditor = scheduleAuditor;
        this.scheduleAutoAssigner = scheduleAutoAssigner;
    }

    @PostMapping
    public ResponseEntity<ScheduleRes> create(@RequestBody ScheduleReq req) {
        // TODO: add req validation: @NotNull, @NotBlank, timestamps, ...
        // TODO: trim name

        var shiftReqs = req.shifts() != null ? req.shifts() : List.<ShiftReq>of();

        var shifts = shiftReqs.stream().map(s -> Shift.of(
                s.startDatetime(),
                s.endDatetime(),
                s.location(),
                s.requiredHeadcount(),
                s.requiredSkills()
        )).toList();

        var schedule = Schedule.of(
                req.name(),
                req.startDate(),
                req.endDate(),
                shifts
        );

        scheduleRepository.insert(schedule);

        return ResponseEntity.status(HttpStatus.CREATED).body(ScheduleRes.from(schedule, List.of()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScheduleRes> get(@PathVariable String id) throws EntityNotFoundException {
        var schedule = scheduleRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Schedule", id));

        var assignments = assignmentRepository.listByScheduleId(id);

        return ResponseEntity.ok(ScheduleRes.from(schedule, assignments));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<?> assign(@PathVariable String id, @RequestBody AssignmentReq req) throws EntityNotFoundException {
        var schedule = scheduleRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Schedule", id));
        var employee = employeeRepository.findById(req.employeeId()).orElseThrow(() -> new EntityNotFoundException("Employee", req.employeeId()));
        var shift = shiftRepository.findById(req.shiftId()).orElseThrow(() -> new EntityNotFoundException("Shift", req.shiftId()));

        var existingAssignment = assignmentRepository.findByScheduleIdAndEmployeeIdAndShiftId(schedule.getId(), employee.getId(), shift.getId());
        if (existingAssignment.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ErrorRes("Employee %s is already assigned to shift %s".formatted(employee.getId(), shift.getId()))
            );
        }

        var newAssignment = Assignment.of(
                employee.getId(),
                shift.getId(),
                schedule.getId()
        );

        assignmentRepository.insert(newAssignment);

        return ResponseEntity.status(HttpStatus.CREATED).body(AssignmentRes.from(newAssignment));
    }

    @DeleteMapping("/{id}/assign")
    public ResponseEntity<Void> unassign(
            @PathVariable String id,
            @RequestParam String employeeId,
            @RequestParam String shiftId) throws EntityNotFoundException {
        var schedule = scheduleRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Schedule", id));

        var assignment = assignmentRepository.findByScheduleIdAndEmployeeIdAndShiftId(schedule.getId(), employeeId, shiftId)
                .orElseThrow(() -> new EntityNotFoundException("Assignment not found for employee %s and shift %s".formatted(employeeId, shiftId)));

        assignmentRepository.deleteById(assignment.getId());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/conflicts")
    public ResponseEntity<ScheduleConflictRes> conflicts(@PathVariable String id) throws EntityNotFoundException {
        var schedule = this.scheduleRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Schedule", id));
        var assignments = this.assignmentRepository.listByScheduleId(schedule.getId());
        var employees = this.employeeRepository.listByScheduleId(schedule.getId());

        var violations = this.scheduleAuditor.audit(schedule, assignments, employees);

        return ResponseEntity.ok(ScheduleConflictRes.from(violations));
    }

    @PostMapping("/{id}/auto-assign")
    public ResponseEntity<ScheduleRes> autoAssign(@PathVariable String id) throws EntityNotFoundException {
        var schedule = this.scheduleRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Schedule", id));
        var assignments = this.assignmentRepository.listByScheduleId(id);
        var employees = this.employeeRepository.listCandidatesForSchedule(id);

        var newAssignments = this.scheduleAutoAssigner.assign(schedule, assignments, employees);
        this.assignmentRepository.insertAll(newAssignments);

        var updatedSchedule = this.scheduleRepository.findById(schedule.getId());
        var updatedAssignments = this.assignmentRepository.listByScheduleId(id);

        return ResponseEntity.ok(ScheduleRes.from(updatedSchedule.get(), updatedAssignments));
    }
}
