# Tasks: Core Domain Entities

**Input**: Design documents from `specs/002-domain-entities/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md

**Tests**: Not required in this phase — entity unit tests deferred to a later feature.

**Organization**: Tasks grouped by user story (US1–US4), with shared value objects in the
Foundational phase since they are prerequisites for the entity classes that follow.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[Story]**: Which user story this task belongs to (US1–US4)

---

## Phase 1: Setup

**Purpose**: Clear the domain package placeholder so real classes can be created.

- [x] T001 Delete `src/main/java/com/sse/domain/.gitkeep`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Shared types (enum + value object) that entity classes depend on. MUST complete
before any user story phase can begin.

**⚠️ CRITICAL**: No entity work can begin until T002 and T003 are complete.

- [x] T002 [P] Create `ContractType` enum (`FULL_TIME`, `PART_TIME`) in `src/main/java/com/sse/domain/ContractType.java`
- [x] T003 [P] Create `AvailabilityWindow` record (`Instant start`, `Instant end`) in `src/main/java/com/sse/domain/AvailabilityWindow.java`

**Checkpoint**: `ContractType` and `AvailabilityWindow` exist and compile — entity phases can now proceed in parallel.

---

## Phase 3: User Story 1 — Employee Entity (Priority: P1) 🎯 MVP

**Goal**: Represent a workforce member with identity, contract, weekly-hour cap, skills, and
availability windows as an in-memory value.

**Independent Test**: Instantiate `Employee` with all required fields; verify every getter
returns the expected value; confirm the skills and availability windows lists are defensive
copies (mutations to originals do not affect the stored lists).

- [x] T004 [P] [US1] Create `Employee` class (private final fields, all-args constructor, getters, `List.copyOf` for skills and availabilityWindows, id-based equals/hashCode) in `src/main/java/com/sse/domain/Employee.java`
- [x] T005 [P] [US1] Create `EmployeeRepository` interface with `Optional<Employee> findById(String id)` in `src/main/java/com/sse/domain/EmployeeRepository.java`

**Checkpoint**: `Employee` and `EmployeeRepository` compile; employee values can be created and queried in memory.

---

## Phase 4: User Story 2 — Shift Entity (Priority: P1)

**Goal**: Represent a work period with a UTC time range, location, headcount requirement,
and required skills as an in-memory value.

**Independent Test**: Instantiate `Shift` with all required fields; verify every getter
returns the expected value; confirm requiredSkills is a defensive copy.

- [x] T006 [P] [US2] Create `Shift` class (private final fields, all-args constructor, getters, `List.copyOf` for requiredSkills, id-based equals/hashCode) in `src/main/java/com/sse/domain/Shift.java`
- [x] T007 [P] [US2] Create `ShiftRepository` interface with `Optional<Shift> findById(String id)` in `src/main/java/com/sse/domain/ShiftRepository.java`

**Checkpoint**: `Shift` and `ShiftRepository` compile; shift values can be created and queried in memory.

---

## Phase 5: User Story 3 — Schedule Entity (Priority: P2)

**Goal**: Represent a named planning period that groups shifts via a domain method, and
expose the shift collection as unmodifiable.

**Independent Test**: Instantiate `Schedule`; call `addShift` twice; verify `getShifts()`
returns both shifts; verify the returned list is unmodifiable (throws on mutation attempt).

- [x] T008 [P] [US3] Create `Schedule` class (private final id/name/startDate/endDate, mutable internal `shifts` list, `addShift(Shift)` domain method, `getShifts()` returning `Collections.unmodifiableList`, id-based equals/hashCode) in `src/main/java/com/sse/domain/Schedule.java`
- [x] T009 [P] [US3] Create `ScheduleRepository` interface with `Optional<Schedule> findById(String id)` in `src/main/java/com/sse/domain/ScheduleRepository.java`

**Checkpoint**: `Schedule` and `ScheduleRepository` compile; shifts can be added and the unmodifiable list retrieved.

---

## Phase 6: User Story 4 — Assignment Entity (Priority: P2)

**Goal**: Represent the link between an employee and a shift within a schedule, identified
by the combination of employeeId, shiftId, and scheduleId.

**Independent Test**: Instantiate `Assignment` with all four fields; verify each getter
returns the expected ID string; confirm two assignments with the same employeeId+shiftId
are distinguishable (equals based on assignment id, not the composite key).

- [x] T010 [P] [US4] Create `Assignment` class (private final id/employeeId/shiftId/scheduleId, all-args constructor, getters, id-based equals/hashCode) in `src/main/java/com/sse/domain/Assignment.java`
- [x] T011 [P] [US4] Create `AssignmentRepository` interface with `Optional<Assignment> findById(String id)` in `src/main/java/com/sse/domain/AssignmentRepository.java`

**Checkpoint**: `Assignment` and `AssignmentRepository` compile; assignment values can be created and all component IDs retrieved.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [x] T012 Verify the full domain package compiles cleanly with `mvn compile` (no warnings, no framework imports)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately.
- **Foundational (Phase 2)**: Depends on Phase 1 — BLOCKS all entity phases.
- **US1 (Phase 3)**: Depends on Phase 2 (`ContractType`, `AvailabilityWindow` required by `Employee`).
- **US2 (Phase 4)**: Depends on Phase 2 — no dependency on US1.
- **US3 (Phase 5)**: Depends on Phase 2 and US2 (`Shift` required by `Schedule.addShift`).
- **US4 (Phase 6)**: Depends on Phase 2 — no dependency on US1/US3.
- **Polish (Phase 7)**: Depends on all entity phases completing.

### User Story Dependencies

- **US1 (Employee)**: After Foundational — independent of US2/US3/US4.
- **US2 (Shift)**: After Foundational — independent of US1/US3/US4.
- **US3 (Schedule)**: After US2 (references `Shift` in `addShift`).
- **US4 (Assignment)**: After Foundational — independent of US1/US2/US3.

### Within Each User Story

- Entity class before repository interface (interface references the entity type).
- Both tasks in a story are parallelisable once the foundational types exist.

### Parallel Opportunities

- T002 and T003 (Foundational) can run in parallel.
- T004+T005, T006+T007, T008+T009, T010+T011 are each parallelisable within their story.
- US1, US2, and US4 can all start concurrently after Phase 2 completes.
- US3 must wait for US2 (needs `Shift`), but US3's two tasks are parallelisable.

---

## Parallel Example: After Foundational Phase

```text
# Once T002 and T003 are done, all three stories below can start simultaneously:

[US1] T004 Employee.java          [US2] T006 Shift.java          [US4] T010 Assignment.java
[US1] T005 EmployeeRepository     [US2] T007 ShiftRepository      [US4] T011 AssignmentRepository

# US3 starts after US2 finishes:
[US3] T008 Schedule.java
[US3] T009 ScheduleRepository
```

---

## Implementation Strategy

### MVP First (US1 + US2)

1. Phase 1: Setup (T001)
2. Phase 2: Foundational (T002, T003)
3. Phase 3: US1 — Employee (T004, T005)
4. Phase 4: US2 — Shift (T006, T007)
5. **STOP and VALIDATE**: Employee and Shift instantiate and compile correctly.

### Incremental Delivery

1. Setup + Foundational → shared types ready
2. US1 + US2 in parallel → Employee and Shift working
3. US3 (needs Shift first) → Schedule working
4. US4 in parallel with US3 → Assignment working
5. Polish → full domain compiles cleanly

---

## Notes

- No framework imports (`spring`, `javax`, `jakarta`) are permitted in any `com.sse.domain` class.
- No setters — all fields are `private final`; use the all-args constructor.
- `equals`/`hashCode` are id-only for all four entity classes.
- `AvailabilityWindow` uses record-generated all-fields equality (value object, no identity).
- `Schedule.shifts` is the only mutable field; it is exposed only via `Collections.unmodifiableList`.
- Repository interfaces define only `findById` in this phase; further methods are added in later features.
