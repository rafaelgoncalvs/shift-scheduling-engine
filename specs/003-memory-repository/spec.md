# Feature Specification: In-Memory Repository

**Feature Branch**: `003-memory-repository`
**Created**: 2026-05-12
**Status**: Draft
**Input**: User description: "add in-memory repository"

## User Scenarios & Testing

### User Story 1 — Employee Storage (Priority: P1)

A workforce manager needs the system to store and retrieve employee records during a
session so that scheduling decisions can be made against a live workforce roster.

**Why this priority**: All other scheduling operations depend on employees existing in
storage. No shift assignment or conflict check can run without employees being findable
by ID or email.

**Independent Test**: An employee record can be saved, retrieved by its unique ID,
retrieved by email, listed with all others, and removed — all without any other entity
type being present.

**Acceptance Scenarios**:

1. **Given** a valid employee record, **When** it is saved, **Then** it can be retrieved
   by its ID and all field values match exactly.
2. **Given** a saved employee, **When** a lookup is performed by email address, **Then**
   the correct employee record is returned.
3. **Given** multiple saved employees, **When** all employees are listed, **Then** every
   saved record appears in the result.
4. **Given** a saved employee, **When** it is deleted by ID, **Then** subsequent lookups
   by that ID return no result.
5. **Given** two employees with the same email are saved, **Then** the duplication is
   detectable (the second save does not silently overwrite or create a duplicate).

---

### User Story 2 — Shift Storage (Priority: P1)

A workforce manager needs the system to store and retrieve shift records so that
scheduling decisions can reference the correct time window, location, and staffing
requirements for each work period.

**Why this priority**: Shifts are the second core entity — schedule and assignment
operations cannot function without shifts being findable by ID and by schedule.

**Independent Test**: A shift record can be saved, retrieved by ID, listed by schedule,
and removed — without requiring employees or assignments to exist.

**Acceptance Scenarios**:

1. **Given** a valid shift record, **When** it is saved, **Then** it can be retrieved by
   its ID with all field values intact.
2. **Given** multiple shifts belonging to the same schedule, **When** shifts are listed
   for that schedule ID, **Then** all of them are returned and no shifts from other
   schedules appear.
3. **Given** a saved shift, **When** it is deleted by ID, **Then** it no longer appears
   in any subsequent lookup.

---

### User Story 3 — Schedule Storage (Priority: P2)

A workforce manager needs the system to store and retrieve schedule records so that
planning periods can be referenced when assigning employees to shifts and checking
conflicts.

**Why this priority**: Schedules provide the organisational context for assignments and
conflict checks. They must be retrievable before the assignment or evaluation features
can function.

**Independent Test**: A schedule record can be saved, retrieved by ID, and listed —
independently of whether any shifts, employees, or assignments exist.

**Acceptance Scenarios**:

1. **Given** a valid schedule record, **When** it is saved, **Then** it can be retrieved
   by its ID with all field values intact.
2. **Given** multiple saved schedules, **When** all schedules are listed, **Then** every
   saved record is present.
3. **Given** a saved schedule, **When** it is deleted by ID, **Then** it no longer
   appears in any subsequent lookup.

---

### User Story 4 — Assignment Storage (Priority: P2)

The system needs to record which employee is assigned to which shift within a schedule,
and make those assignments queryable by schedule, by employee, and by the combination of
employee and shift.

**Why this priority**: Assignments are the output of scheduling and the primary input to
conflict detection. Without assignment storage, no conflict rule can be evaluated.

**Independent Test**: An assignment record can be saved, retrieved by schedule ID,
retrieved by employee ID, and removed by the employee + shift + schedule combination.

**Acceptance Scenarios**:

1. **Given** a valid assignment, **When** it is saved, **Then** it is retrievable by the
   schedule ID it belongs to.
2. **Given** multiple assignments for the same employee, **When** assignments are listed
   by employee ID, **Then** all of that employee's assignments are returned.
3. **Given** an existing assignment, **When** a lookup is performed by employee ID and
   shift ID together, **Then** the matching assignment is returned.
4. **Given** an existing assignment, **When** it is removed by the employee + shift +
   schedule combination, **Then** subsequent lookups return no result for that combination.
5. **Given** two assignments with the same employee ID and shift ID within the same
   schedule are attempted, **Then** the duplicate is detectable.

---

### User Story 5 — Seed Data on Startup (Priority: P3)

A system operator needs the application to load a pre-defined set of employees,
shifts, schedules, and assignments automatically on startup so that the scheduling API
is immediately testable without manual data entry.

**Why this priority**: Without seed data the API returns empty results on every request,
making evaluation and demo impossible. This is required for the assessment to be
exercisable out of the box.

**Independent Test**: Starting the application with no prior state results in all seed
employees, shifts, schedules, and assignments being retrievable through the storage layer
immediately, matching the reference data in TECH_TEST.md.

**Acceptance Scenarios**:

1. **Given** the application starts fresh, **When** all employees are listed, **Then**
   the full set of seed employees from TECH_TEST.md is present.
2. **Given** the application starts fresh, **When** all schedules and their shifts are
   listed, **Then** they match the seed data in TECH_TEST.md.
3. **Given** the application starts fresh, **When** assignments are listed for any seed
   schedule, **Then** the seed assignments are present.

---

### Edge Cases

- What if a record with a duplicate ID is saved? The latest save must overwrite the
  existing record (last-write wins) without error.
- What if a lookup is performed for an ID that does not exist? An explicit "not found"
  result must be returned — not an error.
- What if the storage is queried before any records are saved? An empty collection must
  be returned — not an error.
- What if a delete is attempted for an ID that does not exist? The operation must
  complete silently without error.
- What happens to stored data when the application restarts? Data does not survive
  restarts — this is expected and acceptable for in-memory storage.

## Requirements

### Functional Requirements

- **FR-001**: The system MUST be able to save, retrieve by ID, list all, and delete by
  ID for each of the four entity types: Employee, Shift, Schedule, and Assignment.
- **FR-002**: The system MUST be able to retrieve employees by their unique email address.
- **FR-003**: The system MUST be able to retrieve all shifts belonging to a given schedule ID.
- **FR-004**: The system MUST be able to retrieve all assignments belonging to a given
  schedule ID.
- **FR-005**: The system MUST be able to retrieve all assignments belonging to a given
  employee ID.
- **FR-006**: The system MUST be able to retrieve a specific assignment by the combination
  of employee ID and shift ID.
- **FR-007**: The system MUST be able to delete a specific assignment by the combination
  of employee ID, shift ID, and schedule ID.
- **FR-008**: The storage layer MUST return an explicit empty result (not an error) when
  a lookup finds no matching records.
- **FR-009**: All stored data MUST be accessible for the lifetime of the application
  session and need not survive a restart.
- **FR-010**: The application MUST automatically load the seed data from TECH_TEST.md on
  startup so the API is immediately usable without manual data entry.
- **FR-011**: Each storage implementation MUST implement the corresponding repository
  contract defined in the domain layer without modifying those contracts.

### Key Entities

- **Employee**: Stored and retrieved by unique ID or email; listed in full.
- **Shift**: Stored and retrieved by unique ID; listed by schedule ID.
- **Schedule**: Stored and retrieved by unique ID; listed in full.
- **Assignment**: Stored and retrieved by ID, schedule ID, employee ID, or the
  employee + shift composite; deleted by the employee + shift + schedule composite.

## Success Criteria

### Measurable Outcomes

- **SC-001**: All four entity types can be saved and retrieved with 100% field-value
  fidelity in every case — no data loss or transformation on round-trip.
- **SC-002**: Every query method returns results in constant or linear time relative to
  the number of stored records — no quadratic lookups.
- **SC-003**: The application starts up with all seed data accessible within the normal
  application boot time.
- **SC-004**: All storage operations complete without throwing exceptions for valid inputs,
  including empty-result lookups and no-op deletes.

## Assumptions

- In-memory storage uses the application process's memory; data does not survive restarts.
- Concurrent write safety is required since Spring Boot may serve multiple requests in
  parallel — the storage layer must be thread-safe.
- The seed data set is fixed and defined entirely in TECH_TEST.md; no additional seed
  records are introduced.
- Repository contracts (interfaces) in the domain layer are extended in this phase to
  include all query methods required by the API (save, findAll, delete, composite lookups).
- No data validation beyond what the domain entity constructors already enforce is added
  at the storage layer.
