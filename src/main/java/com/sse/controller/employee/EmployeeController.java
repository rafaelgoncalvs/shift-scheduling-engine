package com.sse.controller.employee;

import com.sse.controller.errors.ErrorRes;
import com.sse.controller.shift.ShiftRes;
import com.sse.domain.employee.EmailInUseException;
import com.sse.domain.employee.Employee;
import com.sse.controller.errors.EntityNotFoundException;
import com.sse.domain.employee.EmployeeRepository;
import com.sse.domain.shift.ShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;

    public EmployeeController(EmployeeRepository employeeRepository, ShiftRepository shiftRepository) {
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody EmployeeReq req) {
        // TODO: add validation: @NotNull, @NotBlank, ...
        // TODO: trim fields

        var employee = Employee.of(
                req.name(),
                req.email(),
                req.contractType(),
                req.maxWeeklyHours(),
                req.skills(),
                req.availabilityWindows().stream().map(AvailabilityWindowDto::toDomain).toList()
        );

        try {
            employeeRepository.insert(employee);
        } catch (EmailInUseException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(new ErrorRes(e.getMessage()));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(EmployeeRes.from(employee));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeRes> get(@PathVariable String id) throws EntityNotFoundException {
        var employee = employeeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Employee", id));

        return ResponseEntity.ok(EmployeeRes.from(employee));
    }

    @GetMapping("/{id}/schedule")
    public ResponseEntity<List<ShiftRes>> getAssignedShifts(
            @PathVariable String id,
            @RequestParam(required = false) String week) throws EntityNotFoundException {
        employeeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Employee", id));

        if (week != null) {
            if (!week.matches("\\d{4}-W\\d{2}")) {
                throw new DateTimeParseException("Invalid week format, expected YYYY-Www", week, 0);
            }

            var weekMonday = LocalDate.parse(week + "-1", DateTimeFormatter.ISO_WEEK_DATE);
            var from = weekMonday.atStartOfDay();
            var to = weekMonday.plusDays(7).atStartOfDay();

            var shifts = shiftRepository.findByEmployeeIdWithinPeriod(id, from, to).stream()
                    .map(ShiftRes::from)
                    .toList();

            return ResponseEntity.ok(shifts);
        }

        var shifts = shiftRepository.findByEmployeeId(id).stream()
                    .map(ShiftRes::from)
                    .toList();

        return ResponseEntity.ok(shifts);
    }
}
