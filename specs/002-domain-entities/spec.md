# Feature Specification: Core Domain Entities

**Feature Branch**: `002-domain-entities`
**Created**: 2026-05-12
**Status**: Draft
**Input**: User description: "implement core domain entities — Employee, Shift, Schedule, Assignment"

## User Scenarios & Testing

### User Story 1 — Employee Entity (Priority: P1)

A workforce manager needs the system to represent an employee with all information
required to make scheduling decisions: their identity, their contract type, how many
hours per week they can work, what skills they hold, and when they are available to work.

**Why this priority**: Employee is the most fundamental entity — all scheduling decisions
revolve around employee constraints and capabilities. Nothing can be assigned without an
employee model that captures these constraints accurately.

**Independent Test**: An Employee value can be created in memory with all required fields,
retrieved with all values intact, and rejected if required fields are missing.

**Acceptance Scenarios**:

1. **Given** a full set of employee data, **When** an Employee record is created,
   **Then** it holds the id, name, email, contract type, max weekly hours, skills,
   and availability windows without loss.
2. **Given** two Employee records are created with the same email, **When** the
   system validates uniqueness, **Then** the duplication is detectable.
3. **Given** an Employee record, **When** the skills list is queried,
   **Then** it returns all skills as-submitted with no transformation.
4. **Given** an Employee record, **When** the availability windows are queried,
   **Then** the start day, end day, and time range values are preserved as-submitted.

---

### User Story 2 — Shift Entity (Priority: P1)

A workforce manager needs the system to represent a shift with all information required
to determine staffing needs: when the shift runs, where it is, how many employees are
needed, and what skills those employees must possess.

**Why this priority**: Shift is the second core entity — schedule and assignment models
depend on shifts existing and capturing their requirements accurately.

**Independent Test**: A Shift value can be created in memory with all required fields,
and queried to confirm all values are accurate including the time range and skill list.

**Acceptance Scenarios**:

1. **Given** a full set of shift data, **When** a Shift record is created,
   **Then** it holds the id, start datetime, end datetime, location, required
   headcount, and required skills without loss.
2. **Given** a Shift with no required skills, **When** the skills list is queried,
   **Then** an empty list is returned (any employee can fill this shift).
3. **Given** a Shift where the end datetime is before the start datetime,
   **When** the record is validated, **Then** the invalid time range is detectable.

---

### User Story 3 — Schedule Entity (Priority: P2)

A workforce manager needs the system to group shifts into a named schedule covering a
specific date range, providing the planning context for a work period (e.g., a week or
a month of shifts).

**Why this priority**: Schedules give shifts a planning context. Assignment management
requires a schedule to exist, so this must come before assignment modelling.

**Independent Test**: A Schedule value can be created, shifts associated with it,
and the full list of associated shifts retrieved accurately.

**Acceptance Scenarios**:

1. **Given** a schedule name and date range, **When** a Schedule record is created,
   **Then** it holds the id, name, start date, and end date.
2. **Given** a Schedule, **When** shifts are associated with it,
   **Then** the full collection of shifts is retrievable from the schedule.
3. **Given** a Schedule with a start date after its end date, **When** the record
   is validated, **Then** the invalid date range is detectable.

---

### User Story 4 — Assignment Entity (Priority: P2)

The system needs to record which employee is assigned to which shift within a schedule,
forming the link between workforce and work requirements. An assignment is identified
by the combination of employee, shift, and schedule.

**Why this priority**: Assignments are the output of scheduling — all conflict detection
and reporting depends on assignments existing in a structured form.

**Independent Test**: An Assignment value can be created linking an employee to a shift
within a schedule, and the constituent IDs can be retrieved accurately.

**Acceptance Scenarios**:

1. **Given** a valid employee ID, shift ID, and schedule ID, **When** an Assignment
   is created, **Then** it holds all three IDs and an optional unique identifier.
2. **Given** two Assignment records with the same employee ID and shift ID,
   **When** the system checks for duplicates, **Then** the duplication is detectable.
3. **Given** an Assignment, **When** each component ID is queried,
   **Then** the employee ID, shift ID, and schedule ID are returned accurately.

---

### Edge Cases

- What if an Employee's `maxWeeklyHours` is zero or negative? The value must be detectable as invalid.
- What if a Shift's `requiredHeadcount` is zero or negative? The value must be detectable as invalid.
- What if a Schedule's date range does not contain any shifts? An empty shifts collection is valid.
- What if an Employee has no skills listed? An empty skills list is valid — they can fill any no-skill shift.
- What if an Employee has no availability windows? This must be detectable as invalid (the system cannot schedule someone with no availability).

## Requirements

### Functional Requirements

- **FR-001**: An Employee record MUST store: unique id, full name, unique email, contract type (full-time or part-time), maximum weekly hours (positive decimal), a list of zero or more skill identifiers, and one or more availability windows each defined by a UTC start Instant and UTC end Instant.
- **FR-002**: The system MUST be able to detect duplicate employee emails within the same data store.
- **FR-003**: A Shift record MUST store: unique id, start datetime, end datetime, location, required headcount (positive integer), and a list of zero or more required skill identifiers.
- **FR-004**: The system MUST be able to detect a shift where the end datetime is not after the start datetime.
- **FR-005**: A Schedule record MUST store: unique id, name, start date, end date, and a collection of associated shifts.
- **FR-006**: The system MUST be able to detect a schedule where the end date is not after the start date.
- **FR-007**: An Assignment record MUST store: the employee ID, the shift ID, the schedule ID, and optionally a unique identifier.
- **FR-008**: The system MUST be able to detect a duplicate assignment (same employee ID and shift ID within the same schedule).
- **FR-009**: All four entities MUST be representable and retrievable as pure in-memory values with no persistence dependency.
- **FR-010**: The storage interface for each entity MUST be definable independently of any storage implementation. Each interface MUST expose at minimum `findById(String id): Optional<T>` in this phase.

### Key Entities

- **Employee**: A workforce member identified by a unique ID and email. Has a name, a
  contract type (FULL_TIME or PART_TIME), a maximum number of weekly hours (BigDecimal),
  a set of skill identifiers (e.g., FORKLIFT_CERTIFIED, FIRST_AID, SUPERVISOR), and one
  or more availability windows each defined by a UTC start Instant and UTC end Instant.
- **Shift**: A time-bounded work period at a named location. Requires a minimum number of
  employees (headcount) and a set of skill identifiers that assigned employees must all
  possess. Belongs to one Schedule.
- **Schedule**: A named planning period covering a date range. Contains a collection of
  Shifts. Acts as the organisational context for Assignments.
- **Assignment**: A link between one Employee and one Shift within one Schedule. The
  combination of employee ID and shift ID within a schedule is unique.

## Success Criteria

### Measurable Outcomes

- **SC-001**: All four entity types can be created with valid data and all field values
  retrieved without loss or transformation in 100% of cases.
- **SC-002**: Invalid inputs (duplicate email, invalid time range, invalid date range,
  negative headcount, no availability windows) are detectable without requiring a full
  application context.
- **SC-003**: A duplicate assignment (same employee + shift combination) is detectable
  in 100% of cases.
- **SC-004**: Each entity's storage interface can be defined and verified independently
  of any concrete storage implementation.

## Assumptions

- Skill identifiers are free-form strings (e.g., "FORKLIFT_CERTIFIED") with no central
  registry — any string is a valid skill label.
- Contract type is limited to exactly two values: FULL_TIME and PART_TIME.
- Availability windows are defined as a UTC start Instant and UTC end Instant, consistent
  with the Instant type used for shift datetimes. Parsing from ISO-8601 strings happens
  at the service/API boundary, not in the domain.
- Datetimes use ISO-8601 format (e.g., 2026-03-30T06:00:00).
- Dates (for schedule start/end) use ISO-8601 date format (e.g., 2026-03-30).
- A shift with an empty required-skills list is valid — any employee can fill it.
- An employee with an empty skills list is valid — they can only fill no-skill shifts.
- Entity IDs are strings (as specified in TECH_TEST.md, e.g., emp-01, shf-01, sch-001).
- The storage interface for each entity will be defined in the domain layer per the
  constitution's Domain Isolation principle; implementations are out of scope for this spec.
- No HTTP endpoints or service layer classes are introduced in this phase.

## Clarifications

### Session 2026-05-12

- Q: Should AvailabilityWindow be a Java record or a plain class? → A: Java record — it is a value object with no identity; all-fields equality is correct.
- Q: What are the attributes of AvailabilityWindow? → A: `start` (Instant) and `end` (Instant) — an availability window is an absolute UTC time range, consistent with Instant used for shift datetimes.
- Q: What type should Employee.maxWeeklyHours use? → A: `BigDecimal` — supports decimal precision for fractional hours.
