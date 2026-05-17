# Implementation Plan: Core Domain Entities

**Branch**: `002-domain-entities` | **Date**: 2026-05-12 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `specs/002-domain-entities/spec.md`

## Summary

Define and implement the four core domain entities (Employee, Shift, Schedule, Assignment)
as pure Java classes in the `com.sse.domain` package. Entities use constructor-based
initialization, private final fields with public getters, no setters, id-based
equals/hashCode, and zero framework dependencies. Repository interfaces for each entity
are also defined in the domain package, exposing only `findById(String id)` for now,
isolating storage contracts from their implementations. No in-memory implementations
are created in this phase.

## Technical Context

**Language/Version**: Java 21
**Primary Dependencies**: None — pure Java only (no Spring, no persistence framework)
**Storage**: N/A — no storage implementation in this phase; only repository interfaces defined
**Testing**: N/A — no tests in this phase (entity unit tests may be added in a future phase)
**Target Platform**: JVM (runs within the existing Spring Boot 4.0.6 application)
**Project Type**: Domain layer only — pure Java classes and interfaces
**Performance Goals**: N/A — domain model only
**Constraints**: No framework annotations on entities; no setters; Instant for datetimes; id-based equals; BigDecimal for maxWeeklyHours; repository interfaces expose findById only
**Scale/Scope**: 4 entity classes, 2 value objects/enums, 4 repository interfaces (findById only)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| I. Domain Isolation | ✅ PASS | Entities have zero framework imports; repo interfaces live in domain package |
| II. Business Rules as Named Components | N/A | No business rules in this phase |
| III. Layered Package Architecture | ✅ PASS | All classes go in `com.sse.domain`; no cross-layer imports |
| IV. Unit Test Coverage for All Business Rules | N/A | No business rules to test yet |
| V. API Clarity & Meaningful Error Responses | N/A | No endpoints yet |
| VI. Simplicity & Focused Scope | ✅ PASS | Pure Java entities only; no ORM, no Spring annotations; repository interfaces intentionally minimal (findById only) |

**Gate result**: PASS — all applicable principles satisfied. Re-checked after Phase 1: PASS.

## Project Structure

### Documentation (this feature)

```text
specs/002-domain-entities/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit-tasks — not created here)
```

### Source Code (repository root)

```text
src/main/java/com/sse/domain/
├── Employee.java                  # Entity — workforce member
├── Shift.java                     # Entity — work period
├── Schedule.java                  # Entity — planning period grouping shifts
├── Assignment.java                # Entity — employee-to-shift link
├── AvailabilityWindow.java        # Value object — UTC time range (Instant start/end)
├── ContractType.java              # Enum — FULL_TIME | PART_TIME
├── EmployeeRepository.java        # Interface — findById(String id) only
├── ShiftRepository.java           # Interface — findById(String id) only
├── ScheduleRepository.java        # Interface — findById(String id) only
└── AssignmentRepository.java      # Interface — findById(String id) only
```

**Structure Decision**: All domain types live in `com.sse.domain`. The existing
`.gitkeep` in that package is removed once the first class is created. No sub-packages
are needed — the domain is small enough to remain flat.

## Complexity Tracking

> No constitution violations to justify in this phase.
