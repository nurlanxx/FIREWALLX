# FIREWALLX — Intelligent Firewall Rules Simulator

FIREWALLX is a local educational application for learning how prioritized firewall policies evaluate packets. It accepts synthetic packet descriptions, evaluates them in a Java engine, saves the result in SQLite, and explains the matching rule or default policy. It is not a production firewall and does not configure operating system firewalls, inspect interfaces, or capture network traffic.

## Purpose and audience

Firewall policies can be difficult to understand from rule lists alone. FIREWALLX gives university students, instructors, and security learners a safe way to create rules, run examples, and inspect the result. Its goals are to demonstrate first-match processing, IPv4 CIDR matching, policy defaults, persistent audit history, and basic traffic analysis.

## Features

- Rule CRUD with priority, enabled status, IP/CIDR, port, protocol, direction, action, and description.
- Deterministic first enabled match: lower numeric priority runs first; ties use rule ID.
- Configurable ACCEPT or DROP default policy (initially DROP).
- Single and batch packet simulation with validation and explanations.
- SQLite persistence, recent traffic, computed dashboard KPIs, protocol analytics, and source block counts.
- Event records for simulation and rule CRUD, CSV event export, configurable refresh setting, and history clearing.
- Responsive dark dashboard; all displayed counters and charts derive from API/database records.
- Small starter rule set inserted only when no rules exist.

## Requirements and run

Install Java 21 or newer and Maven. The included `run.bat` checks Java and starts the Spring Boot app. Alternatively:

```powershell
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). SQLite is stored at `data/firewallx.db`; the `data` directory is created when Hibernate opens the database. Back up that file to preserve local state. No Docker or external service is needed. Chart.js and the display font are loaded from CDN; offline operation still supports the API and core UI, while charts may not render without internet access.

## Architecture

The application uses a layered Spring Boot structure. `controller` exposes REST APIs, `engine` validates packets and performs deterministic rule evaluation, `repository` provides Spring Data JPA persistence, `domain` contains JPA entities, and `config` initializes starter records. The browser is plain HTML, CSS, and JavaScript with Chart.js. SQLite is the only application database.

### Database structure

| Table | Purpose |
|---|---|
| `firewall_rules` | Rule criteria, precedence, enabled state, and timestamps |
| `packet_records` | Input packet, decision, matched rule snapshot, explanation, timestamp |
| `event_logs` | Event type, severity, description, timestamp |
| `application_settings` | Key/value settings including default policy and refresh interval |

Packet-to-rule matching is retained as a logical ID and name snapshot so historical results remain readable if a rule is edited or removed.

### Rule evaluation algorithm

1. Validate IPv4 source and destination addresses, destination port (0–65535), protocol, and direction.
2. Load rules ordered by ascending priority and ID.
3. Skip disabled rules. For each remaining rule, compare source and destination exact IPv4/CIDR criteria, port, protocol, and direction. `ANY` matches any value.
4. Stop at the first rule matching every criterion and return its ACCEPT or DROP action.
5. If no rule matches, use the stored default policy (DROP initially).
6. Persist packet decision and an event record; return the rule and explanation to the caller.

No real packets are transmitted. A successful simulation is a database record only.

## REST API

| Method | Path | Description |
|---|---|---|
| GET, POST | `/api/rules` | List rules / create rule |
| GET, PUT, DELETE | `/api/rules/{id}` | Read, update, delete rule |
| POST | `/api/simulator/simulate` | Evaluate one packet |
| POST | `/api/simulator/batch` | Evaluate up to 100 packets |
| GET | `/api/simulator/history` | Latest 100 simulations |
| GET | `/api/dashboard/statistics` | Real rule and packet totals |
| GET | `/api/dashboard/activity` | Latest packet activity |
| GET | `/api/traffic`, `/api/traffic/statistics` | Traffic records and summary |
| GET | `/api/logs` | Event records |
| GET | `/api/logs/export` | CSV event export |
| GET, PUT | `/api/settings` | Read and update settings |
| DELETE | `/api/settings/history` | Clear simulated packet history |

JSON validation failures return HTTP 400; missing rule IDs return HTTP 404. The batch limit is 100 requests. The API is intended for local educational use and has no authentication layer.

## Application modules

Dashboard shows computed packet/rule KPIs, actual decision distribution, recent packet activity, and a traffic chart. Firewall Rules supports search, protocol/action filters, CRUD, and enabled state editing. Packet Simulator validates and submits examples. Traffic Monitor filters saved records and refreshes periodically. Event Logs presents simulation and rule CRUD events and exports CSV. Analytics summarizes real protocols and blocked sources. Settings persist the default policy and refresh interval and allow packet history clearing.

## UML diagrams

PlantUML sources are in `docs/uml/`: use case (actors and capabilities), class (entities and service dependencies), sequence (simulation request), activity (validation and evaluation flow), component (browser/API/engine/repositories/database), deployment (local workstation), state (packet lifecycle), ER (SQLite tables), and package (Java module dependencies).

## Testing

```powershell
mvn test
```

Tests cover IPv4/CIDR edge cases and packet request value behavior. Run the full Spring Boot integration suite with Maven when dependencies are available. The current test suite does not yet cover all requested persistence, controller, and engine outcomes.

## Example usage

Create a TCP/443 packet from `192.168.1.100` to `10.0.0.10`, outbound. The starter “Allow HTTPS” priority-10 rule matches and returns ACCEPT. TCP/23 matches “Block Telnet” and returns DROP. A packet with no matching rule receives the configured default policy. Rule edits are immediately used by later simulations.

## Screenshots

Add screenshots here after launching the application: dashboard, rule list, packet decision, traffic monitor, analytics.

## Security considerations and limitations

This is a teaching simulator, not a production firewall. It has no authentication, authorization, CSRF protection, or rate limiting and should remain bound to a trusted local environment. Only IPv4 rule matching is implemented; packet history pagination is currently limited to the latest 100 records, while the UI filters the loaded set. Refresh interval is stored as a setting; the monitor currently refreshes at a fixed 10 seconds. Demonstration rules are added once when the rule table is empty; sample packets are not seeded. Analytics are intentionally concise and derived from stored results.

Future work could add integration tests for the complete engine, pagination/filtering at the API, richer time-series aggregation, import/export of rules, authentication, and offline vendor assets.

## Project structure

```text
src/main/java/com/firewallx/  application, domain, engine, repositories, API, bootstrap
src/main/resources/static/    dashboard HTML, CSS, JavaScript
src/test/java/                JUnit tests
docs/uml/                     nine PlantUML diagrams
```

## License

Educational project. No license has been selected; add a license file before redistributing under an open-source license.
