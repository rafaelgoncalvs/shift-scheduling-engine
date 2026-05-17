# Implementation Plan: In-Memory Repository

**Branch**: `003-memory-repository` | **Date**: 2026-05-12 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `specs/003-memory-repository/spec.md`

## Summary

Implement in-memory storage for the four domain entities (Employee, Shift, Schedule,
Assignment) using a shared `Database` singleton class and four `{Entity}InMemoryRepository`
classes wired together via Spring dependency injection. Each repository implements only the
methods already declared in its existing domain interface — no interface expansion. Populate
the `Database` on startup with the seed data from TECH_TEST.md.

## Technical Context

**Language/Version**: Java 21
**Primary Dependencies**: Spring Boot 4.0.6 (`@Component`, `@Repository`, `@Autowired`, `@PostConstruct`)
**Storage**: In-memory via `ConcurrentHashMap` — no database
**Testing**: N/A — no tests in this phase
**Target Platform**: JVM / Spring Boot 4.0.6
**Project Type**: Infrastructure layer — repository implementations only
**Performance Goals**: O(1) for map lookups; O(n) for collection scans
**Constraints**:
  - `Database` must be a singleton shared by all repositories; no framework
    annotations permitted in `com.sse.domain` or `com.sse.domain.entities`
  - Repository implementations use `@Repository`; `Database` uses `@Component`
  - Implement only the methods declared in the existing interfaces — do not expand them
**Scale/Scope**: 1 Database class, 4 InMemory repository classes, seed data for
  5 employees + 5 shifts + 1 schedule

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| I. Domain Isolation | ✅ PASS | Spring annotations remain in `com.sse.infra.repo` only; domain interfaces in `com.sse.domain.repo` have no framework imports |
| II. Business Rules as Named Components | N/A | No business rules in this phase |
| III. Layered Package Architecture | ✅ PASS | `Database` and InMemory repositories in `com.sse.infra.repo`; interfaces stay in `com.sse.domain.repo` |
| IV. Unit Test Coverage for All Business Rules | N/A | No business rules in this phase |
| V. API Clarity & Meaningful Error Responses | N/A | No endpoints in this phase |
| VI. Simplicity & Focused Scope | ✅ PASS | `ConcurrentHashMap` with `@PostConstruct` seed; no ORM, no reflection, no extra abstractions; interfaces not expanded |

**Gate result**: PASS — all applicable principles satisfied.

## Project Structure

### Documentation (this feature)

```text
specs/003-memory-repository/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit-tasks)
```

### Source Code

```text
src/main/java/com/sse/
├── domain/
│   └── repo/
│       ├── EmployeeRepository.java       (unchanged — listByScheduleId only)
│       ├── ShiftRepository.java          (unchanged — findById only)
│       ├── ScheduleRepository.java       (unchanged — findById only)
│       └── AssignmentRepository.java     (unchanged — listByScheduleId only)
└── infra/
    └── repo/
        ├── Database.java                 (@Component singleton; ConcurrentHashMaps + @PostConstruct seed)
        ├── EmployeeInMemoryRepository.java    (@Repository implements EmployeeRepository)
        ├── ShiftInMemoryRepository.java       (@Repository implements ShiftRepository)
        ├── ScheduleInMemoryRepository.java    (@Repository implements ScheduleRepository)
        └── AssignmentInMemoryRepository.java  (@Repository implements AssignmentRepository)
```

## Complexity Tracking

> No constitution violations to justify in this phase.
