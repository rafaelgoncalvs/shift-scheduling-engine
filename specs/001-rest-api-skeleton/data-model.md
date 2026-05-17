# Data Model: Spring Boot Application Skeleton

**Feature**: `001-rest-api-skeleton`
**Date**: 2026-05-12

## Status

No domain entities are introduced in this skeleton phase.

The domain package (`com.sse.domain`) is created as an empty package. Domain
entities (Employee, Shift, Schedule, Assignment) and repository interfaces will be
defined and documented in the next spec phase.

## Planned Entities (for reference — defined in subsequent specs)

| Entity | Package | Description |
|--------|---------|-------------|
| Employee | `com.sse.domain` | Worker with skills, availability, contract constraints |
| Shift | `com.sse.domain` | Time-bounded work period requiring qualified employees |
| Schedule | `com.sse.domain` | Named grouping of shifts over a date range |
| Assignment | `com.sse.domain` | Link between an employee and a shift within a schedule |

Repository interfaces for each entity will also live in `com.sse.domain` and
be implemented in `com.scheduler.infra.repo`.
