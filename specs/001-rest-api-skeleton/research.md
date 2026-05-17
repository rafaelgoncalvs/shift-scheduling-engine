# Research: Spring Boot Application Skeleton

**Feature**: `001-rest-api-skeleton`
**Date**: 2026-05-12

## Decision 1: Spring Boot Version

**Decision**: Use Spring Boot **4.0.6** (latest stable as of 2026-05-12).

**Rationale**: The TECH_TEST.md specifies "Spring Boot 4+". Spring Boot 4.x targets
Spring Framework 7.x and requires Java 21 as its minimum baseline, which aligns exactly
with the project's Java 21 requirement. The `spring-boot-starter-parent` BOM at version
4.0.6 handles all transitive dependency alignment, including JUnit 5 and AssertJ.

**Alternatives considered**:
- Spring Boot 3.x: Rejected — user explicitly specified 4.x; 3.x targets Spring Framework
  6.x and Java 17 baseline.
- Spring Boot 2.x: Rejected — targets Spring Framework 5.x; incompatible direction.
- Manual dependency management without BOM: Rejected — higher maintenance burden; the
  parent POM approach is the Spring-recommended default for new projects.

---

## Decision 2: Maven Group ID and Artifact ID

**Decision**:
- `groupId`: `com.sse`
- `artifactId`: `sse`
- `version`: `0.0.1-SNAPSHOT`

**Rationale**: `sse` is the user-specified abbreviation for Shift Scheduling Engine.
Using it as both the group ID suffix and artifact ID keeps naming consistent throughout
the project (package names, jar file, application class).

**Alternatives considered**:
- `com.scheduler` / `shift-scheduler`: Previously planned; replaced by user instruction.
- `io.github.<username>.sse`: Over-engineered for an internal assessment.

---

## Decision 3: Base Package Name

**Decision**: `com.sse`

**Rationale**: Matches the group ID and user-specified application abbreviation. Sub-packages
(`com.sse.controller`, `com.sse.service`, `com.sse.domain`, `com.sse.infra.repo`) are
unambiguous and map exactly to the constitution's four-layer architecture.

**Alternatives considered**:
- `com.scheduler`: Previously planned; replaced by user instruction to use `sse`.

---

## Decision 4: Application Entry Point Name

**Decision**: `SSEApplication`

**Rationale**: User explicitly specified `sse` for the `@SpringBootApplication` entry
point. `SSEApplication` follows Spring Boot naming convention (PascalCase + "Application"
suffix). Component scanning defaults to the base package of this class (`com.sse`),
ensuring all sub-packages are picked up automatically.

---

## Decision 5: Empty Package Representation

**Decision**: Use a `.gitkeep` placeholder file in each empty package directory so
the layer structure is visible and tracked in git from the first commit.

**Rationale**: Java does not compile empty packages, and git does not track empty
directories. A `.gitkeep` ensures the four layers exist in version control before any
classes are added, making the architectural intent clear during code review.

**Alternatives considered**:
- Package-info.java: Valid alternative, but adds noise for an empty package skeleton.
- No placeholder: Rejected — empty dirs won't appear in git, defeating the purpose.

---

## Decision 6: Context Load Test

**Decision**: Include a single `SSEApplicationTests` class that verifies
the Spring application context loads without errors.

**Rationale**: Spring Boot generates this test by default (`@SpringBootTest`). It acts
as a smoke test ensuring no missing beans or misconfigured components at startup. It is
the only test in this skeleton phase.

**Alternatives considered**:
- No tests: Rejected — FR-001/FR-002 require the project to compile and start; a
  context load test verifies both automatically.

---

## Decision 7: application.properties Content

**Decision**: Minimal configuration — set `spring.application.name=sse` and
`server.port=8080`.

**Rationale**: No additional configuration is needed for the skeleton. Port 8080 is the
Spring Boot default and is conventional for local REST API development.
