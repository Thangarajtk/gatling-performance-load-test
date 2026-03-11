# Gatling Load Testing Framework

A production-ready Gatling framework for API performance and load testing, built with Java and Maven. Designed for maintainability, reusability, and seamless CI/CD integration.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Core Components](#core-components)
- [Simulations](#simulations)
- [Configuration Reference](#configuration-reference)
- [Running Tests](#running-tests)
- [Report Generation](#report-generation)
- [CI/CD Integration](#cicd-integration)
- [Best Practices](#best-practices)
- [Troubleshooting](#troubleshooting)

---

## Overview

This framework provides a structured, layered approach to performance testing the [RESTful Booker API](https://restful-booker.herokuapp.com). It separates concerns across four distinct layers: protocol configuration, scenario definition, simulation orchestration, and report generation — following the KISS principle to keep each layer focused and independently testable.

**Key capabilities:**

- Reusable scenario chains decoupled from simulation configuration
- Thread-safe authentication token management with automatic expiry handling
- Typed, validated configuration via the OWNER library
- Automated consolidated HTML report generation from raw Gatling metrics

---

## Architecture

```
src/
├── main/
│   ├── java/
│   │   ├── config/              # Typed configuration (OWNER library)
│   │   ├── constants/           # Shared constants
│   │   ├── exceptions/          # Custom exception types
│   │   └── utils/
│   │       └── ReportUtils.java # FreeMarker-based report generator
│   └── resources/
│       ├── templates/
│       │   └── simulation-report.ftl  # HTML report template
│       └── application.properties
└── test/
    ├── java/
    │   ├── protocol/
    │   │   └── HttpProtocolBuilderFactory.java  # HTTP client configuration
    │   ├── scenario/
    │   │   ├── BookingScenarios.java   # Reusable scenario chains
    │   │   ├── AuthScenario.java       # Authentication scenario steps
    │   │   └── TokenManager.java      # Thread-safe token store
    │   └── simulation/
    │       ├── BaseSimulation.java                         # Lifecycle base class
    │       └── restfulbooker/
    │           ├── BookingSimulation.java                  # Smoke test
    │           └── BookingSimulationFullTest.java          # Full load test
    └── resources/
        ├── gatling.conf
        ├── logback-test.xml
        └── testdata/
```

### Design Decisions

| Decision | Rationale |
|---|---|
| Config read at field-declaration time | `setUp()` is called during object construction, before Gatling invokes `before()`. Reading config at the field level ensures the correct values are always used. |
| Scenarios separate from simulations | Scenario chains can be composed and reused across multiple simulation classes without duplication. |
| `AtomicReference` for token storage | Lock-free thread safety for concurrent virtual users without synchronization overhead. |
| FreeMarker for report templating | Clean separation between report logic and HTML structure; templates are editable without touching Java code. |

---

## Core Components

### `protocol/HttpProtocolBuilderFactory`

Centralises all HTTP client configuration: base URL, common headers, connection pool settings, and response validation defaults. All simulations share a single protocol instance, ensuring consistent behaviour.

### `scenario/BookingScenarios`

Defines reusable Gatling `ScenarioBuilder` chains that can be injected into any simulation:

| Method | Description |
|---|---|
| `simpleBookingScenario()` | Fetches all booking IDs — used for smoke tests |
| `fullBookingScenario(username, password, thinkTime)` | Complete workflow: list → create → retrieve → authenticate → delete |

Separating scenario logic from simulation configuration means load profiles (user counts, ramp durations) can change without touching the scenario steps.

### `scenario/AuthScenario`

Encapsulates all authentication steps against the `/auth` endpoint:

| Method | Description |
|---|---|
| `authenticateAndGetToken(username, password)` | Calls `/auth` and stores the token in `TokenManager` |
| `authenticateOnly(username, password)` | Auth call without session storage |
| `withStoredToken()` | Injects the stored token from `TokenManager` into subsequent requests |

### `scenario/TokenManager`

Singleton, thread-safe token store backed by `AtomicReference`. Provides lock-free read/write operations suitable for high-concurrency virtual user injection.

| Method | Description |
|---|---|
| `getInstance()` | Returns the singleton instance (double-checked locking) |
| `setToken(token)` | Stores token atomically |
| `getToken()` | Returns token if valid (checks 1-hour expiry), otherwise `null` |
| `hasValidToken()` | Returns `true` if a non-expired token is held |
| `reset()` | Clears token and timestamp — call in `before()` for a clean test run |

### `config/ConfigProperties`

OWNER-backed typed configuration interface. All properties are declared as methods with return types, eliminating stringly-typed `System.getProperty()` calls and providing default-value support at the interface level.

### `utils/ReportUtils`

Reads `target/gatling/lastRun.txt` to discover simulation output directories, parses each `js/stats.js` file for raw metrics, and renders a consolidated HTML report via a FreeMarker template. No hardcoded sample data — all output is derived from actual test runs.

---

## Simulations

### `BookingSimulation` — Smoke Test

Injects a single virtual user with no ramp-up to validate baseline API availability and assertion correctness. Intended to run as a pipeline gate before load tests are triggered.

**Scenario:** `GET /booking`

**Injection:**
```
1 user → immediately
```

### `BookingSimulationFullTest` — Load Test

Ramps users gradually over a configurable period, executing the full booking workflow per user with configurable think time between steps.

**Scenario:** `GET /booking` → `POST /booking` → `GET /booking/{id}` → `POST /auth` → `DELETE /booking/{id}`

**Injection:**
```
5s quiet period → ramp N users over R seconds → enforce max duration T seconds
```
All values (`N`, `R`, `T`) are configurable via `application.properties`.

---

## Configuration Reference

All properties live in `src/test/resources/application.properties`.

| Property | Default | Description |
|---|---|---|
| `booking.api.base.url` | `https://restful-booker.herokuapp.com` | Target API base URL |
| `booking.api.users` | `5` | Number of virtual users to inject |
| `booking.api.ramp.duration.seconds` | `10` | Duration of the ramp-up phase |
| `booking.api.test.duration.seconds` | `20` | Maximum total test duration |
| `booking.api.think.time.seconds` | `2` | Pause between scenario steps |
| `booking.api.auth.username` | `admin` | Username for `/auth` requests |
| `booking.api.auth.password` | `password123` | Password for `/auth` requests |

> **Note:** Credentials should be externalised via environment variables in CI/CD pipelines rather than committed to version control.

---

## Running Tests

### Smoke Test
```bash
mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulation
```

### Full Load Test
```bash
mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulationFullTest
```

### Override load parameters at runtime
```bash
mvn gatling:test \
  -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulationFullTest \
  -Dbooking.api.users=20 \
  -Dbooking.api.ramp.duration.seconds=30 \
  -Dbooking.api.test.duration.seconds=120
```

### Generate Consolidated Report
```bash
mvn exec:java@generate-report
```

The report is written to `target/gatling/consolidated-report.html`.

---

## Report Generation

The report generator runs as a separate Maven execution phase and produces a single consolidated HTML report from all simulation runs listed in `target/gatling/lastRun.txt`.

**Processing pipeline:**

1. Read `target/gatling/lastRun.txt` → discover run directories
2. Parse `<run-dir>/js/stats.js` → extract raw Gatling metrics (total, ok, ko, percentiles, throughput)
3. Parse `<run-dir>/simulation.log` → extract class name and assertion failures
4. Render `simulation-report.ftl` via FreeMarker → write `consolidated-report.html`

**Report contents:**

- Overall pass/fail status across all simulations
- Per-simulation response-time metrics: min, p50, p75, p95, p99, max, mean, std dev
- Per-request breakdown with pass rate and response-time distribution
- Assertion failure details extracted from simulation logs

---

## CI/CD Integration

The recommended pipeline stage order:

```
1. mvn compile
2. mvn gatling:test (BookingSimulation — smoke gate)
3. mvn gatling:test (BookingSimulationFullTest — load test)
4. mvn exec:java@generate-report
5. Publish consolidated-report.html as a build artefact
```

To fail the build on assertion failures, Gatling exits with a non-zero code when any assertion defined in the simulation does not pass. No additional configuration is required.

---

## Best Practices

- **Keep simulations thin.** Load profiles (users, durations) belong in the simulation class. Scenario steps belong in `BookingScenarios`. Never mix them.
- **Read config at field-declaration time.** Gatling calls `setUp()` during object construction, before `before()` is invoked. Config fields must be initialised before the instance initializer runs.
- **Reset shared state in `before()`.** Call `TokenManager.getInstance().reset()` to prevent token state from leaking between test runs, especially in multi-simulation executions.
- **One scenario, many simulations.** Define scenario chains once in `BookingScenarios` and reference them from multiple simulation classes with different injection profiles.
- **Externalise credentials.** Pass `booking.api.auth.username` and `booking.api.auth.password` as environment variables in CI rather than storing them in `application.properties`.

---

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| Report shows `–` for all metrics | `js/stats.js` was not found or could not be parsed | Confirm a simulation ran successfully and `target/gatling/<run-dir>/js/stats.js` exists |
| Start time shows wrong date | Gatling folder suffix is `yyyyMMddHHmmssSSS`, not epoch-ms | Ensure `ReportUtils.parseStartTime()` uses `DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")` |
| Load test uses hardcoded defaults | Config was read in `before()` instead of at field-declaration time | Move all `CONFIG_PROPERTIES.*` calls to field initialisers |
| `401` / `403` on delete requests | Auth token expired or `TokenManager` not reset between runs | Call `TokenManager.getInstance().reset()` in `before()` |
| High failure rate under load | Target API rate limiting or network saturation | Reduce `booking.api.users` or increase `booking.api.think.time.seconds` |