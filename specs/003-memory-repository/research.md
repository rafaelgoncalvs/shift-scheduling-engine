# Research: In-Memory Repository

**Feature**: `003-memory-repository`
**Date**: 2026-05-12

## Decision 1: @Component for Database, @Repository for Implementations

**Decision**: Annotate `Database` with `@Component` so Spring manages it as a singleton.
Annotate each InMemory repository implementation with `@Repository` (a specialisation of
`@Component` that signals persistence-layer intent and triggers Spring's persistence
exception translation).

**Rationale**: A `@Component` singleton ensures every `@Repository` implementation reads
and writes the same in-memory maps. `@Repository` is semantically more precise than
`@Component` for persistence classes and is the Spring-idiomatic choice for data-access
objects. Spring DI injects the `Database` singleton into each repository via constructor
injection — no static state, no manual wiring needed.

**Alternatives considered**:
- `@Component` on repository implementations: Valid but less expressive; `@Repository`
  signals data-access intent to both developers and Spring itself.
- Static class or Singleton pattern for Database: Rejected — bypasses Spring DI and
  makes testing harder.
- `@Bean` on a configuration class for Database: Valid but adds a config file for no
  benefit; `@Component` is simpler and equally correct here.

---

## Decision 2: ConcurrentHashMap for In-Memory Maps

**Decision**: Use `ConcurrentHashMap<String, T>` for each entity collection in `Database`.

**Rationale**: Spring Boot serves requests on a thread pool. Multiple concurrent requests
can read and write the maps simultaneously. `ConcurrentHashMap` provides thread-safe
O(1) get/put without requiring explicit `synchronized` blocks in the repositories.

**Alternatives considered**:
- `HashMap`: Rejected — not thread-safe; concurrent writes cause data corruption.
- `Collections.synchronizedMap(new HashMap<>())`: Valid but coarser locking than
  `ConcurrentHashMap`; lower throughput under concurrent load.
- `@Synchronized` on each repository method: More verbose and still requires the
  underlying map to be safe; `ConcurrentHashMap` handles this at the data structure level.

---

## Decision 3: Seed Data in @PostConstruct on Database

**Decision**: Populate all seed data inside a `@PostConstruct`-annotated `seed()` method
on `Database`. This runs once, after Spring constructs the bean and injects dependencies,
before any HTTP request is served.

**Rationale**: `@PostConstruct` is the idiomatic Spring hook for one-time initialization
logic. Placing the seed logic on `Database` keeps all state initialisation in the class
that owns the state. Restarting the application always re-creates the `Database` bean and
re-runs `seed()`, naturally restoring the original data.

**Alternatives considered**:
- `ApplicationRunner` / `CommandLineRunner`: Valid but decouples initialization from the
  class that holds the state; `@PostConstruct` is more cohesive.
- Populate via a separate `DataLoader` component: Overly complex for a fixed seed set;
  `@PostConstruct` on `Database` is sufficient and more discoverable.

---

## Decision 4: Constructor Injection for Repository Implementations

**Decision**: Each InMemory repository declares a constructor that takes `Database` as
its sole parameter. Spring injects the singleton via the constructor.

**Rationale**: Constructor injection is recommended by Spring as it makes dependencies
explicit, allows the repository to be instantiated in tests without a Spring context,
and guarantees the `Database` reference is non-null when any repository method runs.

**Alternatives considered**:
- `@Autowired` field injection: Discouraged — field is null until Spring processes
  annotations; cannot instantiate in plain unit tests.
- Setter injection: Valid but allows a partially-constructed state where `database` is
  null between construction and wiring.

---

## Decision 5: No Repository Interface Expansion

**Decision**: Implement only the methods already declared in the existing domain interfaces.
Do not add `save`, `findAll`, `deleteById`, or any other query methods in this phase.

Current interface contracts:
- `EmployeeRepository`: `listByScheduleId(String scheduleId)`
- `ShiftRepository`: `findById(String id)`
- `ScheduleRepository`: `findById(String id)`
- `AssignmentRepository`: `listByScheduleId(String scheduleId)`

**Rationale**: The InMemory repositories exist to satisfy the contracts already needed by
`ScheduleConflictService`. Adding more methods now would be speculative — those methods
belong to the API layer feature, which will expand the interfaces as part of its own
implementation phase. Following YAGNI keeps this phase focused and avoids binding the
API design to infrastructure-layer decisions made prematurely.

**Alternatives considered**:
- Expand interfaces to the full API surface now: Rejected — adds complexity beyond what
  any current consumer requires; interface expansion is deferred to the API feature.

---

## Decision 6: AvailabilityWindow Seed Representation

**Decision**: Represent each employee's "Mon–Fri 06:00–22:00" availability as a single
`AvailabilityWindow` per week: `start = 2026-03-30T06:00:00Z`, `end = 2026-04-03T22:00:00Z`.
This covers the entire assessment week with one window per employee.

**Rationale**: `AvailabilityWindow(Instant start, Instant end)` is an absolute time range.
A per-day representation (five separate windows per employee) would fail to cover
shf-05 (Tue 22:00–Wed 06:00) because no single-day window spans midnight. A single
Mon–Fri window correctly covers all shifts in the seed schedule and correctly rejects the
Saturday availability scenario from TECH_TEST.md (Scenario E).

**Alternatives considered**:
- Five windows per employee (one per day): Fails for overnight shifts that span two days.
- Changing `AvailabilityWindow` back to `DayOfWeek + LocalTime` fields: Would require
  revising the domain entity and all rules that use it; out of scope for this feature.

---

## Decision 7: Shift Storage in Database.shifts and Schedule.shifts

**Decision**: During seed, store each shift both in `Database.shifts` (indexed by ID)
and in its schedule's internal shifts list via `schedule.addShift()`. This dual
registration is a seed-time concern only — no `ShiftRepository` method currently
requires listing shifts by schedule ID.

**Rationale**: `ShiftRepository.findById` needs O(1) lookup, satisfied by
`Database.shifts`. Storing shifts inside the `Schedule` object keeps the schedule's
internal state consistent for rules (e.g., `ScheduleConflictsEvaluator` calls
`schedule.getShifts()`). Future `listByScheduleId` implementations can delegate to
`database.schedules.get(scheduleId).getShifts()` without any structural change.

**Alternatives considered**:
- Seed shifts only into `Database.shifts`: Leaves `Schedule.getShifts()` empty, breaking
  the evaluator which reads shifts from the schedule object directly.
