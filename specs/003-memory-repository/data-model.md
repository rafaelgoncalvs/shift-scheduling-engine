# Data Model: In-Memory Repository

**Feature**: `003-memory-repository`
**Date**: 2026-05-12

All new classes live in `com.sse.infra.repo`. Repository interfaces live in
`com.sse.domain.repo`. No framework imports are permitted in `com.sse.domain`.

Repository interfaces are **not expanded** — each InMemory implementation provides
only the methods already declared in the existing interface.

---

## Database (Shared In-Memory State)

```
@Component
class Database
  + ConcurrentHashMap<String, Employee>   employees   = new ConcurrentHashMap<>()
  + ConcurrentHashMap<String, Shift>      shifts      = new ConcurrentHashMap<>()
  + ConcurrentHashMap<String, Schedule>   schedules   = new ConcurrentHashMap<>()
  + ConcurrentHashMap<String, Assignment> assignments = new ConcurrentHashMap<>()

  @PostConstruct seed()   // populates all four maps with TECH_TEST.md data (see below)
```

Spring creates one instance; the same reference is injected into every repository.

---

## Repository Interfaces (unchanged — com.sse.domain.repo)

### EmployeeRepository

```
interface EmployeeRepository
  List<Employee> listByScheduleId(String scheduleId)
```

### ShiftRepository

```
interface ShiftRepository
  Optional<Shift> findById(String id)
```

### ScheduleRepository

```
interface ScheduleRepository
  Optional<Schedule> findById(String id)
```

### AssignmentRepository

```
interface AssignmentRepository
  List<Assignment> listByScheduleId(String scheduleId)
```

---

## InMemory Repository Implementations (com.sse.infra.repo)

Each class is annotated `@Repository` and receives `Database` via its constructor.

### EmployeeInMemoryRepository

```
@Repository
class EmployeeInMemoryRepository implements EmployeeRepository
  - Database database

  constructor(Database database)

  listByScheduleId(String scheduleId)
    → assignments for scheduleId → employeeIds → map to employees from database.employees
```

### ShiftInMemoryRepository

```
@Repository
class ShiftInMemoryRepository implements ShiftRepository
  - Database database

  constructor(Database database)

  findById(String id)   → Optional.ofNullable(database.shifts.get(id))
```

### ScheduleInMemoryRepository

```
@Repository
class ScheduleInMemoryRepository implements ScheduleRepository
  - Database database

  constructor(Database database)

  findById(String id)   → Optional.ofNullable(database.schedules.get(id))
```

### AssignmentInMemoryRepository

```
@Repository
class AssignmentInMemoryRepository implements AssignmentRepository
  - Database database

  constructor(Database database)

  listByScheduleId(String scheduleId)
    → database.assignments.values().stream().filter(a → a.getScheduleId().equals(scheduleId)).toList()
```

---

## Seed Data (Database.seed())

All datetime values are UTC.

### Schedule

| ID      | Name               | Start Date | End Date   |
|---------|--------------------|------------|------------|
| sch-001 | Week 2026-03-30    | 2026-03-30 | 2026-04-05 |

### Shifts (all belong to sch-001)

| ID     | Start (UTC)          | End (UTC)            | Location    | Headcount | Required Skills    |
|--------|----------------------|----------------------|-------------|-----------|--------------------|
| shf-01 | 2026-03-30T06:00:00Z | 2026-03-30T14:00:00Z | Warehouse A | 2         | FORKLIFT_CERTIFIED |
| shf-02 | 2026-03-30T14:00:00Z | 2026-03-30T22:00:00Z | Warehouse A | 2         | FORKLIFT_CERTIFIED |
| shf-03 | 2026-03-30T08:00:00Z | 2026-03-30T16:00:00Z | Office      | 1         | SUPERVISOR         |
| shf-04 | 2026-03-31T06:00:00Z | 2026-03-31T14:00:00Z | Warehouse A | 1         | FORKLIFT_CERTIFIED |
| shf-05 | 2026-03-31T22:00:00Z | 2026-04-01T06:00:00Z | Warehouse B | 2         | FIRST_AID          |

### Employees

Availability for all employees: one `AvailabilityWindow(2026-03-30T06:00:00Z, 2026-04-03T22:00:00Z)`

| ID     | Name           | Contract  | Max Weekly Hours | Skills                              |
|--------|----------------|-----------|------------------|-------------------------------------|
| emp-01 | Alice Johnson  | FULL_TIME | 40               | SUPERVISOR, FIRST_AID               |
| emp-02 | Bob Smith      | FULL_TIME | 40               | FORKLIFT_CERTIFIED                  |
| emp-03 | Carol White    | PART_TIME | 20               | FIRST_AID                           |
| emp-04 | David Brown    | FULL_TIME | 40               | FORKLIFT_CERTIFIED, SUPERVISOR      |
| emp-05 | Eva Martinez   | PART_TIME | 20               | FIRST_AID, FORKLIFT_CERTIFIED       |

Emails: `{firstname}.{lastname}@sse.com` (e.g. `alice.johnson@sse.com`)

### Assignments

None pre-populated. All shifts start unassigned.

---

## Project Structure

```
src/main/java/com/sse/
├── domain/
│   ├── entities/                         (existing — no changes)
│   ├── repo/
│   │   ├── EmployeeRepository.java       (unchanged)
│   │   ├── ShiftRepository.java          (unchanged)
│   │   ├── ScheduleRepository.java       (unchanged)
│   │   └── AssignmentRepository.java     (unchanged)
│   └── ...                               (rules, evaluator — no changes)
└── infra/
    └── repo/
        ├── Database.java                 (new — @Component singleton + seed)
        ├── EmployeeInMemoryRepository.java    (new — @Repository)
        ├── ShiftInMemoryRepository.java       (new — @Repository)
        ├── ScheduleInMemoryRepository.java    (new — @Repository)
        └── AssignmentInMemoryRepository.java  (new — @Repository)
```
