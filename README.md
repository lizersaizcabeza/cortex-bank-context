# Cortex Bank

Cortex Bank is a portfolio project built as three independently deployable applications with a central repository for shared architecture, development rules, and event contracts.

## Repositories

| Repository | Responsibility | Main technologies |
|---|---|---|
| `bank-demo` | Banking operations, ledger, and business events | Spring Boot, PostgreSQL, Kafka |
| `cortex-sentinel` | Telemetry ingestion, deterministic incident detection, and incident management | Spring Boot, PostgreSQL, Kafka; Redis in a later phase |
| `cortex-ai-engine` | Natural-language scenario planning and incident analysis | Spring Boot, Spring AI, PostgreSQL |
| `cortex-bank-context` | Shared architecture, rules, and event contracts | Documentation and Avro schemas |

Banking and Observability are modular monoliths, not separate services per module. The three applications communicate over REST for synchronous requests and Kafka for asynchronous events.

## Communication

| Producer | Consumer | Channel | Purpose |
|---|---|---|---|
| AI Engine | Banking | REST | Request banking operations for scenarios |
| AI Engine | Observability | REST | Query incidents |
| Banking | Observability | Kafka | Publish business events and telemetry |
| Observability | AI Engine | Kafka | Request incident analysis |
| AI Engine | Observability | Kafka | Publish analysis results |

Kafka topics: `banking.events`, `observability.logs`, `observability.incidents`, `ai.analysis.requests`, `ai.analysis.results`, and `ai.scenarios.commands`. Dead-letter queues are to be introduced with their consumers.

## Architecture decisions

- Define API and Avro event contracts before implementing producers and consumers.
- Banking operations use the Transactional Outbox pattern: persist the domain change and event in one PostgreSQL transaction, then publish from the outbox.
- PostgreSQL is the primary store, with separate schemas owned by each application. Kafka is required; Redis is planned for a later phase. MongoDB is not part of the architecture.
- Observability detection is deterministic and rule-based; it does not use Spring AI or an LLM.
- The AI Engine can plan scenarios and analyze incidents, but must request banking actions through Banking's REST API and never change balances directly.
- The AI Engine's local Ollama model context is limited; prompts must enforce a strict context budget.
- Technical observability uses Prometheus, Grafana, Loki, Tempo, and the OpenTelemetry Collector.
- Local deployment is planned with Docker Compose; AWS ECS Fargate, RDS, and Terraform are the cloud target.

## Event contracts

Shared Avro schemas are stored in [`contracts/`](contracts/). The initial contract is [`TransferCompleted.avsc`](contracts/TransferCompleted.avsc), published on `banking.events`. Extend this directory as additional event types are agreed.

See [`AGENTS.md`](AGENTS.md) for the system-wide development rules and component responsibilities.
