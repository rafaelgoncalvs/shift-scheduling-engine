# Tasks: In-Memory Repository

**Input**: Design documents from `specs/003-memory-repository/`
**Prerequisites**: plan.md, spec.md, data-model.md, research.md

**Tests**: No tests in this phase (none requested in spec).

**Scope**: Implement only the methods already declared in the existing domain interfaces.
Do not expand those interfaces. Use `@Repository` for implementations, `@Component` for `Database`.

**Existing interfaces**:
- `EmployeeRepository`: `listByScheduleId(String scheduleId)`
- `ShiftRepository`: `findById(String id)`
- `ScheduleRepository`: `findById(String id)`
- `AssignmentRepository`: `listByScheduleId(String scheduleId)`

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to

---

## Phase 1: Setup

**Purpose**: Verify the `com.sse.infra.repo` package exists and is on the compiler's path.

- [x] T001 Confirm `src/main/java/com/sse/infra/repo/` exists (already contains `InMemoryScheduleConflictDataRepository.java` — no new directory needed)

---

## Phase 2: Foundational — Database Singleton

**Purpose**: Create the shared in-memory state container that all repositories depend on.

**⚠️ CRITICAL**: No repository implementation can be completed until this phase is done.

- [x] T002 Create `Database.java` in `src/main/java/com/sse/infra/repo/Database.java` — annotated `@Component`; four public `ConcurrentHashMap` fields (`employees`, `shifts`, `schedules`, `assignments`); empty `@PostConstruct seed()` method stub

**Checkpoint**: `Database` bean wires into Spring context; all four maps initialise to empty.

---

## Phase 3: User Story 5 — Seed Data on Startup (Priority: P3)

**Goal**: The application loads all TECH_TEST.md records on startup so the API is immediately usable.

**Independent Test**: Start the application; query the in-memory maps directly; verify 5 employees, 5 shifts, and 1 schedule are present.

### Implementation for User Story 5

- [x] T003 [US5] Implement `Database.seed()` in `src/main/java/com/sse/infra/repo/Database.java`:
  - Schedule `sch-001` ("Week 2026-03-30", 2026-03-30 → 2026-04-05) → `schedules` map
  - Shifts shf-01 through shf-05 (see data-model.md for start/end/location/headcount/skills) → `shifts` map + `schedule.addShift()` for each
  - Employees emp-01 through emp-05 (Alice Johnson, Bob Smith, Carol White, David Brown, Eva Martinez; emails `firstname.lastname@sse.com`; one `AvailabilityWindow(2026-03-30T06:00:00Z, 2026-04-03T22:00:00Z)`) → `employees` map
  - Leave `assignments` map empty

**Checkpoint**: On startup, `database.employees` has 5 entries, `database.shifts` has 5 entries, `database.schedules` has 1 entry with 5 shifts in its list, `database.assignments` is empty.

---

## Phase 4: User Story 1 — Employee Storage (Priority: P1)

**Goal**: `EmployeeRepository.listByScheduleId` is satisfied by an in-memory implementation.

**Independent Test**: Call `listByScheduleId("sch-001")` after startup; verify zero employees (no assignments seeded).

### Implementation for User Story 1

- [x] T004 [P] [US1] Create `EmployeeInMemoryRepository.java` in `src/main/java/com/sse/infra/repo/EmployeeInMemoryRepository.java` — annotated `@Repository`; constructor takes `Database database`; implement `listByScheduleId(String scheduleId)`: stream `database.assignments.values()`, filter by scheduleId, collect distinct employeeIds, map each to `database.employees.get(id)`, filter non-null, return as `List<Employee>`

**Checkpoint**: Spring autowires `EmployeeInMemoryRepository` where `EmployeeRepository` is required; `listByScheduleId` returns an empty list against the seed data (no assignments seeded).

---

## Phase 5: User Story 2 — Shift Storage (Priority: P1)

**Goal**: `ShiftRepository.findById` is satisfied by an in-memory implementation.

**Independent Test**: Call `findById("shf-01")` after startup; verify the Warehouse A morning shift is returned.

### Implementation for User Story 2

- [x] T005 [P] [US2] Create `ShiftInMemoryRepository.java` in `src/main/java/com/sse/infra/repo/ShiftInMemoryRepository.java` — annotated `@Repository`; constructor takes `Database database`; implement `findById(String id)`: return `Optional.ofNullable(database.shifts.get(id))`

**Checkpoint**: Spring autowires `ShiftInMemoryRepository` where `ShiftRepository` is required; `findById("shf-01")` returns the seeded shift.

---

## Phase 6: User Story 3 — Schedule Storage (Priority: P2)

**Goal**: `ScheduleRepository.findById` is satisfied by an in-memory implementation.

**Independent Test**: Call `findById("sch-001")` after startup; verify the seeded schedule with 5 shifts is returned.

### Implementation for User Story 3

- [x] T006 [P] [US3] Create `ScheduleInMemoryRepository.java` in `src/main/java/com/sse/infra/repo/ScheduleInMemoryRepository.java` — annotated `@Repository`; constructor takes `Database database`; implement `findById(String id)`: return `Optional.ofNullable(database.schedules.get(id))`

**Checkpoint**: Spring autowires `ScheduleInMemoryRepository` where `ScheduleRepository` is required; `findById("sch-001")` returns the seeded schedule.

---

## Phase 7: User Story 4 — Assignment Storage (Priority: P2)

**Goal**: `AssignmentRepository.listByScheduleId` is satisfied by an in-memory implementation.

**Independent Test**: Call `listByScheduleId("sch-001")` after startup; verify an empty list (no assignments seeded).

### Implementation for User Story 4

- [x] T007 [P] [US4] Create `AssignmentInMemoryRepository.java` in `src/main/java/com/sse/infra/repo/AssignmentInMemoryRepository.java` — annotated `@Repository`; constructor takes `Database database`; implement `listByScheduleId(String scheduleId)`: stream `database.assignments.values()`, filter by scheduleId, return as `List<Assignment>`

**Checkpoint**: Spring autowires `AssignmentInMemoryRepository` where `AssignmentRepository` is required; `listByScheduleId("sch-001")` returns an empty list against the seed data.

---

## Phase 8: Polish & Verification

**Purpose**: Confirm Spring wiring is complete and the application starts without errors.

- [x] T008 Start the application (`./mvnw spring-boot:run`) and verify no `NoSuchBeanDefinitionException` or `UnsatisfiedDependencyException` errors appear in the startup log
- [x] T009 Confirm `ScheduleConflictService` wires correctly — it depends on `EmployeeRepository`, `ScheduleRepository`, and `AssignmentRepository`; all three now have implementations

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can verify immediately
- **Foundational (Phase 2)**: Depends on Phase 1 — `Database` is the shared singleton; BLOCKS all repository phases
- **US5 Seed (Phase 3)**: Depends on Phase 2 — populates the maps created in Database
- **US1–US4 (Phases 4–7)**: All depend on Phase 2 (Database) and Phase 3 (seed); can run in parallel with each other
- **Polish (Phase 8)**: Depends on all previous phases

### User Story Dependencies

- **US5 (P3 in spec, but foundational here)**: Must complete before startup validation is meaningful
- **US1 (P1)**: Independent of US2–US4; only needs Database
- **US2 (P1)**: Independent of US1, US3, US4; only needs Database
- **US3 (P2)**: Independent of US1, US2, US4; only needs Database
- **US4 (P2)**: Independent of US1, US2, US3; only needs Database

### Parallel Opportunities

T004, T005, T006, T007 can all run in parallel — different files, same Database dependency.

---

## Parallel Example: User Stories 1–4

```text
# After T003 (seed) is complete, launch all four repository tasks together:
Task T004: EmployeeInMemoryRepository.java (listByScheduleId)
Task T005: ShiftInMemoryRepository.java    (findById)
Task T006: ScheduleInMemoryRepository.java (findById)
Task T007: AssignmentInMemoryRepository.java (listByScheduleId)
```

---

## Implementation Strategy

### MVP

1. Complete Phase 1: Setup
2. Complete Phase 2: Database singleton
3. Complete Phase 3: Seed data
4. Complete Phases 4–7 in parallel: four InMemory repositories
5. Complete Phase 8: Verify startup

### Sequential (if working alone)

1. T001 → T002 → T003 → T004 → T005 → T006 → T007 → T008 → T009

---

## Notes

- `[P]` tasks (T004–T007) touch different files — safe to implement simultaneously
- `Database` fields are public by design; repositories read them directly without getters
- `ScheduleConflictService` already declares `EmployeeRepository`, `ScheduleRepository`, and `AssignmentRepository` as constructor parameters — these will now resolve to the InMemory implementations automatically via Spring
- Do not add methods to the domain interfaces in this phase; that belongs to the API feature
