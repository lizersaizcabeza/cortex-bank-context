# Communication and Kafka

| Producer | Consumer | Channel | Purpose |
|---|---|---|---|
| AI Engine | Banking | REST | Request scenario banking operations |
| AI Engine | Observability | REST | Query incidents |
| Banking | Observability | Kafka | Publish banking events |
| Banking | Observability | OpenTelemetry/Kafka | Publish telemetry |
| Observability | AI Engine | Kafka | Request incident analysis |
| AI Engine | Observability | Kafka | Publish analysis results |

Use the established topics:

- `banking.events` — banking business events
- `observability.logs` — structured logs
- `observability.incidents` — detected and updated incidents
- `ai.analysis.requests` — incident-analysis requests
- `ai.analysis.results` — analysis results
- `ai.scenarios.commands` — scenario execution commands

Prevent analysis feedback loops: Observability must filter analysis-result events so they do not trigger another analysis request. Add dead-letter queues with the relevant consumers.

Dead-letter queues are for Kafka messages that consumers cannot process after retries; they are not for normal business outcomes such as rejected payments or transfers.
