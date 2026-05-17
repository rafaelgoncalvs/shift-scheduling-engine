# Research: Core Domain Entities

**Feature**: `002-domain-entities`
**Date**: 2026-05-12

## Decision 1: Java Class vs Record for Entities

**Decision**: Use plain Java classes (not records) for all four entities.

**Rationale**: Java records are immutable value types that generate all-args constructors,
accessors, equals/hashCode, and toString automatically. They are ideal for DTOs and value
objects but are a poor fit for domain entities because:
- Records use component-based equals (all fields) — the domain requires id-based equals.
- Records cannot have custom business methods added cleanly alongside generated accessors.
- The `Schedule` entity needs a mutable `shifts` list managed via a domain method (`addShift`),
  which is incompatible with the fully-immutable record contract.

Using plain classes gives full control over equals/hashCode, field initialization, and the
ability to add domain methods without fighting the record contract.

**Alternatives considered**:
- Java records: Rejected — id-based equals not possible; mutable collection in Schedule
  incompatible; user explicitly specified classes.
- Lombok `@Value` / `@Data`: Rejected — introduces a framework dependency on entities;
  violates the "no framework code in entities" requirement.

---

## Decision 2: Field Encapsulation and Immutability

**Decision**: All fields are `private final`. Getters use standard `getXxx()` naming.
No setters are generated. Mutation that is semantically meaningful is expressed as explicit
domain methods (e.g., `Schedule.addShift(Shift)`).

**Rationale**: Immutable fields prevent accidental state corruption. The absence of setters
forces callers to use domain methods, keeping business intent visible. The user explicitly
stated: "if properties need to change we'll introduce proper methods to do it later."

**Alternatives considered**:
- Mutable fields with setters: Rejected — hides business intent; allows arbitrary state
  mutation outside the domain.
- All fields final with no mutation path: Would require immutable Schedule with a new
  shifts list on every add — premature complexity for this phase.

---

## Decision 3: Timestamp Type for Shift Datetimes

**Decision**: Use `java.time.Instant` for `startDatetime` and `endDatetime` on `Shift`.

**Rationale**: `Instant` represents an unambiguous point on the UTC timeline. It is the
correct choice for shift start/end timestamps because:
- Shifts are absolute points in time, not local clock times.
- `Instant` arithmetic (e.g., computing gap between shifts for RULE-02) is straightforward.
- No timezone ambiguity — REST clients submit ISO-8601 UTC strings; the service layer
  converts them to `Instant` before passing to the domain.

**Alternatives considered**:
- `LocalDateTime`: Rejected — timezone-ambiguous; wrong for absolute scheduling timestamps.
- `ZonedDateTime`: Valid but adds timezone complexity that is unnecessary if the system
  operates in a single implied timezone (UTC). `Instant` is simpler and sufficient.
- `String` (raw ISO-8601): Rejected — moves parsing into the domain; entities should hold
  typed values.

---

## Decision 4: Date Type for Schedule

**Decision**: Use `java.time.LocalDate` for `startDate` and `endDate` on `Schedule`.

**Rationale**: A schedule covers a date range, not a datetime range. `LocalDate` correctly
represents a calendar day without a time component or timezone, matching the TECH_TEST.md
field descriptions ("Schedule start date", "Schedule end date").

---

## Decision 5: Availability Window Representation

**Decision**: Implement `AvailabilityWindow` as a Java **record** with two components:
`start` (Instant) and `end` (Instant). Employee holds a `List<AvailabilityWindow>`.

**Rationale**: An availability window is an absolute UTC time range. Using `Instant` for
both endpoints is consistent with Decision 3 (shift datetimes use Instant), keeps the
type system uniform, and avoids the dual-type complexity of DayOfWeek + LocalTime.
A Java record is ideal — `AvailabilityWindow` is a pure value object with no identity,
and records auto-generate all-fields equality, which is the correct semantic for comparing windows.

**Alternatives considered**:
- `startDayOfWeek` + `endDayOfWeek` + `startTime` + `endTime`: Rejected — four-field
  representation mixes day-of-week and time types; more complex to reason about against
  shift Instants during scheduling rule evaluation.
- Plain class: Valid but more verbose; record is the idiomatic Java 21 choice for value objects.
- `Map<DayOfWeek, List<LocalTime>>`: More compact but loses readability; harder to extend.
- String-based windows: Rejected — parsing belongs at the boundary (service layer), not in
  the domain model.

---

## Decision 6: equals and hashCode Strategy

**Decision**: `equals` and `hashCode` are implemented using only the entity's `id` field.

**Rationale**: Domain entities have identity — two Employee objects with the same ID are
the same employee regardless of the values of their other fields. This is the standard DDD
entity identity contract. Field-based equality (as generated by records or Lombok `@EqualsAndHashCode`)
is correct for value objects, not entities.

**Alternatives considered**:
- All-fields equals: Rejected — conflates identity with value equality.
- No equals override: Rejected — relies on reference equality, which breaks Set/Map lookups.

---

## Decision 7: Repository Interface Design

**Decision**: Define one interface per entity in `com.sse.domain`, each exposing only
`findById(String id): Optional<T>` in this phase. Additional query methods will be
added incrementally as later features require them.

**Rationale**: Repository interfaces live in the domain to express "what the domain needs
from storage" without coupling to any storage technology. Defining only what is needed
now (findById) follows Principle VI (Simplicity) and avoids speculative API surface.
In-memory implementations in `com.sse.infra.repo` depend on these interfaces, never the
reverse. This is the classic ports-and-adapters (hexagonal) pattern, consistent with the
constitution's Domain Isolation principle.

**Alternatives considered**:
- Full repository API upfront (`save`, `findAll`, `findByEmail`, etc.): Rejected — adds
  interface surface not required by any current feature; violates Principle VI.
- Single `Repository<T, ID>` generic interface: Deferred — entity-specific query methods
  added later cannot be expressed generically; per-entity interfaces scale better.
- Spring Data `JpaRepository`: Rejected — violates the "no framework code in entities/domain"
  requirement and introduces a persistence dependency into the domain.
