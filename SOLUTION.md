# Solution — Shift Scheduling Engine

## Key Decisions

### Architectural

The domain layer (`com.sse.domain`) is deliberately agnostic to the persistence layer 
and to all application frameworks, following Domain-Driven Design (DDD) principles.

Domain entities are pure Java classes with no Spring, JPA, or any other framework
annotations. They are designed around business concepts, not persistence or transport
concerns. 

Repository contracts are expressed as plain Java interfaces in the domain
package; concrete in-memory implementations live in `com.sse.infra.repo` and depend on
the domain — never the reverse.

This separation ensures:
- Domain logic can be tested without starting a Spring context or a database.
- The storage technology can be replaced (e.g., in-memory → relational DB) without
  changing any domain code.
- Business rules and entity behaviour are visible and isolated from infrastructure noise.

Decided not to use the application layer to separate the controllers from the domain 
to keep the implementation simple. I'd use this extra layer when more than one external 
layer needs to access the same business logic in the domain.

### Rules

Each of the six business rules is implemented as a small, focused class with a single
responsibility: given an employee and their shifts (or a shift and its assignments), return
any violations. The rules themselves are intentionally simple — no state, no dependencies,
no framework annotations.

The complexity was deliberately pushed into the orchestrators (`ScheduleAuditor` and
`AssignmentAuditor`), which are responsible for preparing the right data structures before
invoking the rules. Both orchestrators pre-compute indexed maps (employee → shifts,
shift → assignments) so each rule receives exactly what it needs in O(1) lookups rather
than performing repeated linear scans. This keeps the rules readable and the performance
cost contained in one place.

This design also respects the Open/Closed Principle: adding a new rule requires only
creating a new class that implements `EmployeeRule` or `ShiftRule` and registering it in
`RulesConfig` — no existing code needs to change.

### Auto-Assign Algorithm
The auto-assign endpoint uses a greedy algorithm with two prioritisation layers:

Most understaffed shifts first — shifts are sorted by the gap between current headcount and required headcount, so the hardest-to-fill shifts are processed before easier ones.

Most-constrained candidate first — when multiple employees are eligible for a shift, the one with the fewest other eligible remaining shifts is assigned first. This preserves specialists (e.g. employees with rare skills) for the shifts that actually need them, rather than letting them be consumed greedily by the first shift that accepts anyone.

## Assumptions

- No need to return all shifts when using the `GET /shifts` endpoint without passing the 
`scheduleId` query param.
- For this challenge only the 6 rules have unit tests as requested. However, all the other 
Java classes should have either unit tests or integration tests (controllers). 
- Skipped some HTTP request payload validations to focus on more important features.   
- No cross validation against multiple schedules was implemented to keep simplicity.
- Shifts can be created without schedule as the seed table demonstrates it.
- Schedules can be created with shifts embedded so the auto-assign feature can be tested.
- For simplicity date and times were all defined in wall-clock times with no timezone. 
This needs to change for real production code.
- The rule name for RULE-03 (Weekly Hours Limit) is `WEEKLY_HOURS_EXCEEDED`, as the spec
does not define an explicit name for it unlike the other rules.
- `DELETE /schedules/{id}/assign` accepts `employeeId` and `shiftId` as query parameters
(the spec allows body or query; query params were chosen for consistency with REST conventions
for DELETE requests without a body).
- `GET /employees/{id}/schedule` treats the `week` query parameter as optional. When omitted,
all assigned shifts across all time are returned.
- The seeded overnight shift `shf-05` (Tue 22:00–Wed 06:00) requires FIRST_AID and spans into
Wednesday. All seeded employees have availability only until 22:00 on weekdays, so this shift
will never be filled by auto-assign without updating their availability windows. This is
intentional to demonstrate the availability rule in action.