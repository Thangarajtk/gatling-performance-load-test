# Gatling Load Testing Framework

A clean and simple Gatling framework for API load testing using Java and Maven.

## Overview

This project provides a structured framework for performance testing APIs using Gatling. It follows KISS (Keep It Simple, Stupid) principles to maintain clean, maintainable, and scalable code.

## Key Features

- **Scenario Separation**: Reusable scenario definitions separated from simulation tests
- **Thread-Safe Authentication**: Built-in auth token management with thread safety
- **HTML Report Generation**: Freemarker-based HTML report templates for test results
- **Configuration Management**: OWNER library for typed configuration access
- **Clean Architecture**: Clear separation of concerns with dedicated packages

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   ├── config/          # Configuration classes
│   │   ├── constants/       # Application constants
│   │   ├── exceptions/      # Custom exceptions
│   │   └── utils/           # Utility classes (ReportUtils)
│   └── resources/
│       ├── templates/       # Freemarker templates
│       │   └── report-template.ftl
│       └── application.properties
└── test/
    ├── java/
    │   ├── protocol/        # HTTP protocol builders
    │   ├── scenario/        # Reusable scenario definitions
    │   │   ├── BookingScenarios.java
    │   │   ├── AuthScenario.java
    │   │   ├── TokenManager.java (AtomicReference-based)
    │   │   └── AuthTokenManager.java (Deprecated)
    │   └── simulation/      # Simulation test classes
    └── resources/
        ├── gatling.conf
        ├── logback-test.xml
        └── testdata/
```

## Core Components

### 1. Scenario Building (`scenario/BookingScenarios.java`)

Contains reusable chains and scenarios for booking API tests:
- `simpleBookingScenario()` - Basic booking retrieval
- `fullBookingScenario()` - Complete workflow (list, create, retrieve, delete)
- Individual chains for each API operation

**Benefits:**
- Separates scenario definition from simulation configuration
- Enables scenario reuse across multiple test classes
- Improves maintainability and testability

### 2. Authentication Scenario (`scenario/AuthScenario.java`)

Handles authentication API calls and token management:
- `authenticateAndGetToken(username, password)` - Calls /auth endpoint and stores token
- `authenticateOnly(username, password)` - Auth without session storage
- `authenticateWithSessionStorage(username, password)` - Full session integration
- `withStoredToken()` - Use token from TokenManager in requests

**Features:**
- Clean separation between API calls and token storage
- Automatic token storage in TokenManager for reuse
- Flexible auth methods for different scenarios
- Proper error handling and logging

### 3. Token Manager (`scenario/TokenManager.java`)

Thread-safe token storage and management using AtomicReference:
- **Singleton Pattern:** Single instance across application
- **AtomicReference:** Lock-free thread-safe token storage
- **Token Expiration:** Automatic 1-hour expiry handling
- **Dual Storage:** Maintains both token and timestamp atomically

**Key Methods:**
- `getInstance()` - Get singleton instance
- `setToken(token)` - Store token atomically
- `getToken()` - Retrieve valid token (checks expiry)
- `getRawToken()` - Get token without expiry check
- `hasValidToken()` - Check if token is valid
- `clearToken()` - Remove stored token
- `getTokenAge()` - Get token age in milliseconds
- `getTokenRemainingValidity()` - Get time until expiry

**Thread Safety:**
- Uses `AtomicReference<String>` for token storage
- Uses `AtomicReference<Long>` for timestamp
- Lock-free operations for better performance
- Singleton with double-checked locking for instance creation

**Usage Example:**
```java
TokenManager tokenManager = TokenManager.getInstance();
tokenManager.setToken("abc123xyz");
String token = tokenManager.getToken();
tokenManager.clearToken();
```

### 4. HTML Report Generation (`utils/ReportUtils.java`)

Freemarker-based report generation:
- `generateReport(dataModel)` - Creates timestamped HTML reports
- `createDefaultDataModel()` - Builds standard report data model

**Template Support:**
Uses `report-template.ftl` for professional HTML report layout with:
- Performance metrics (success rate, response times)
- Scenario-wise breakdown
- Responsive CSS styling

### 4. Configuration Management (`config/ConfigProperties.java`)

OWNER library integration for typed property access:
- Centralized configuration from `application.properties`
- Type-safe property access
- Default value support

## Running Simulations

### Simple Booking Test
```bash
mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulation
```

### Full Booking Test
```bash
mvn gatling:test -Dgatling.simulationClass=simulation.restfulbooker.BookingSimulationFullTest
```

### Generate Consolidated Performance Report
After running any simulation, generate a consolidated HTML report from actual test metrics:

```bash
mvn exec:java@generate-report
```

The report will be generated at `target/gatling/consolidated-report.html` and include:
- **Real-time metrics** extracted from the latest simulation run
- **Per-request breakdown** with individual endpoint performance
- **Success/failure analysis** with detailed statistics
- **Professional visualization** with responsive design

## Report Generation Architecture

### Metrics Collection
The report generation system automatically:
1. Reads `target/gatling/lastRun.txt` to identify the most recent test execution
2. Parses `target/gatling/<simulation-dir>/js/stats.js` which contains raw Gatling metrics
3. Extracts comprehensive statistics including:
   - Total, successful, and failed request counts
   - Min/max/mean response times
   - Response time percentiles (p50, p75, p95, p99)
   - Throughput (requests per second)
   - Per-endpoint performance breakdown

### Output Location
Consolidated HTML reports are placed in `target/gatling/consolidated-report.html` (replacing previous timestamped reports for a single consolidated view)

### Data Sources
All metrics are derived from actual Gatling simulation logs:
- No hardcoded sample data
- Real performance data from your test runs
- Automatically updated after each simulation execution

## Configuration

Edit `src/test/resources/application.properties` to customize test parameters:

```properties
# Booking API Configuration
booking.api.base.url=https://restful-booker.herokuapp.com
booking.api.users=5
booking.api.ramp.duration.seconds=10
booking.api.test.duration.seconds=20
booking.api.think.time.seconds=2
booking.api.auth.username=admin
booking.api.auth.password=password123
```

## Best Practices

1. **Reuse Scenarios**: Create scenarios in `scenario/` package for reuse across multiple simulations
2. **Centralize Configuration**: All environment-specific configuration in `application.properties`
3. **Thread-Safe Operations**: Use `TokenManager` for concurrent token management in multi-threaded tests
4. **Clean Code**: Keep simulation classes focused on load test configuration only
5. **Regular Reports**: Generate consolidated reports after each test run to track performance trends

## Troubleshooting

### Report Generation Issues
- **No metrics in report**: Ensure a simulation has been run before generating the report
- **Report not found**: Check that `target/gatling/consolidated-report.html` exists after running `mvn exec:java@generate-report`

### Authentication Issues
- **Token failures**: Verify credentials in `application.properties` match your test environment
- **401/403 errors**: Check token expiration time in `TokenManager` class

### Performance Test Issues
- **Slow response times**: Check target API availability and network conditions
- **High failure rates**: Review API error responses in Gatling HTML report at `target/gatling/<simulation-dir>/index.html`


