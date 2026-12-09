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

## REST API boundaries

These are the intended responsibilities; REST controllers and endpoint implementations have not yet been implemented in the application repositories. Their shared contracts are maintained in [`contracts/`](#canonical-api-and-event-contracts).

| Application | REST responsibility |
|---|---|
| `bank-demo` | Accept payment and transfer domain operations from the AI Engine. Customer and account records are baseline data queried internally, not managed through REST. The ledger is internal and has no REST API. |
| `cortex-sentinel` | Provide incident queries to the AI Engine. |
| `cortex-ai-engine` | Generate and orchestrate scenarios, call Banking to request operations, and query incidents from Observability. It never changes banking data directly. |

Banking APIs are operation-oriented, not generic CRUD: payment and transfer records cannot be arbitrarily edited or deleted. A transfer is validated and executed synchronously in one request, with a completed or rejected business outcome. Persist the operation outcome and its outbox event atomically; on success, also commit balance changes and ledger entries in that transaction. A rejected transfer does not move funds. Kafka publication happens asynchronously from the outbox. A business rejection is not a dead-letter event. DLQs are for messages that a Kafka consumer cannot process after retries.

Customer and account records are pre-provisioned baseline data with internal query-only access, not scenario-facing REST resources. The ledger remains internal. Payment authorization reserves available funds without immediately debiting the booked balance; capture may settle the full authorization or a smaller variable final amount and release the unused reservation. Define reservation expiry/release behavior before implementing this flow. Require idempotency for mutations and define authentication/authorization before exposing APIs beyond a trusted environment.

## Canonical API and event contracts

The versioned contracts in `contracts/` are the shared source of truth:

- [`contracts/rest/openapi.yaml`](contracts/rest/openapi.yaml) defines the Banking REST API used by `cortex-ai-engine`.
- [`contracts/events/asyncapi.yaml`](contracts/events/asyncapi.yaml) describes Banking's Kafka channel and references the event payloads defined by the canonical Avro schemas in `contracts/events/*.avsc`.
- [`contracts/pom.xml`](contracts/pom.xml) builds the `io.github.lizersaizcabeza:cortex-bank-contracts` Maven artifact, published to [Maven Central](https://central.sonatype.com/artifact/io.github.lizersaizcabeza/cortex-bank-contracts). Version `1.0.0` is released; future releases use immutable semantic versions and matching `contracts-vX.Y.Z` Git tags.

- Applications resolve the pinned, immutable artifact version from Maven Central (or a local Maven cache) and extract files locally when build plugins require them. They must not fetch contracts from mutable branches. See [`contracts/README.md`](contracts/README.md) for artifact contents and [`contracts/RELEASING.md`](contracts/RELEASING.md) for the next release procedure.

## Architecture decisions

- Define API and Avro event contracts before implementing producers and consumers.
- Distribute shared contracts as a versioned Maven Central artifact rather than keeping application-local copies; see [Canonical API and event contracts](#canonical-api-and-event-contracts) for the coordinates and Banking integration.
- Keep pure Java Banking domain entities and value objects independent from JPA and web frameworks; persistence adapters translate between domain and JPA models. When a transfer locks two accounts, acquire locks in UUID order.
- Banking operations use the Transactional Outbox pattern: persist the domain change and event in one PostgreSQL transaction, then publish from the outbox.
- PostgreSQL is the primary store, with separate schemas owned by each application. Kafka is required; Redis is planned for a later phase. MongoDB is not part of the architecture.
- Observability detection is deterministic and rule-based; it does not use Spring AI or an LLM.
- The AI Engine can plan scenarios and analyze incidents, but must request banking actions through Banking's REST API and never change balances directly.
- The AI Engine's local Ollama model context is limited; prompts must enforce a strict context budget.
- Technical observability uses Prometheus, Grafana, Loki, Tempo, and the OpenTelemetry Collector.
- Local deployment is planned with Docker Compose; AWS ECS Fargate, RDS, and Terraform are the cloud target.

## Detailed guidance

Topic-specific contributor guidance is maintained under [`docs/`](docs/): [system architecture](docs/system-architecture.md), [communication and Kafka](docs/communication-and-kafka.md), [event contracts and data ownership](docs/event-contracts-and-data-ownership.md), [Banking](docs/banking-platform.md), [Observability](docs/observability-platform.md), [AI & Scenario Engine](docs/ai-scenario-engine.md), [development and deployment](docs/development-and-deployment.md), and [roadmap context](docs/roadmap-context.md). [`AGENTS.md`](AGENTS.md) is the index to these documents and the wider documentation set.
