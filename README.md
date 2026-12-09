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

## Canonical API and event contracts

The versioned contracts in `contracts/` are the shared source of truth:

- [`contracts/rest/openapi.yaml`](contracts/rest/openapi.yaml) defines the Banking REST API used by `cortex-ai-engine`.
- [`contracts/events/asyncapi.yaml`](contracts/events/asyncapi.yaml) describes Banking's Kafka channel and references the event payloads defined by the canonical Avro schemas in `contracts/events/*.avsc`.
- [`contracts/pom.xml`](contracts/pom.xml) builds the `io.github.lizersaizcabeza:cortex-bank-contracts` Maven artifact. Its Maven version will identify the immutable contract release; publish a matching `contracts-vX.Y.Z` Git tag after the artifact is reviewed and ready.

The Maven module is configured for the Sonatype Central Publisher Portal. Register and verify the `io.github.lizersaizcabeza` namespace using the GitHub account `lizersaizcabeza`; Sonatype can automatically verify the personal namespace when you sign in with GitHub. Configure a Central user token in Maven's `settings.xml` under server ID `central`, and make a GPG signing key available locally. Release builds use the `release-signing` profile; publish a non-SNAPSHOT semantic version and create the matching `contracts-vX.Y.Z` Git tag only for that release. Application repositories declare a released artifact version in their build and extract resources locally where code-generation tools need filesystem inputs. Maven resolves the immutable artifact from Central (or its local cache); applications must not fetch contracts from a mutable branch.

## Architecture decisions

- Define API and Avro event contracts before implementing producers and consumers.
- Distribute the canonical contract bundle through Maven Central as `io.github.lizersaizcabeza:cortex-bank-contracts`, with immutable semantic versions and matching `contracts-vX.Y.Z` tags. The artifact contains the OpenAPI and AsyncAPI documents and Avro schemas, but no generated Avro model classes. The GitHub-backed `groupId` is the repository's Maven publishing namespace; it does not determine Java or Avro package names. Avro event records keep the domain namespace `com.cortexbank.contracts.events`. Banking pins the artifact version with `provided` scope, unpacks Avro schemas into `target/generated-contracts` during Maven's `initialize` phase, then generates Java classes with the Avro plugin before compilation. This gives plugin-based builds a canonical schema source without maintaining duplicate schemas or packaging contract resources into the Banking runtime.
- Banking operations use the Transactional Outbox pattern: persist the domain change and event in one PostgreSQL transaction, then publish from the outbox.
- PostgreSQL is the primary store, with separate schemas owned by each application. Kafka is required; Redis is planned for a later phase. MongoDB is not part of the architecture.
- Observability detection is deterministic and rule-based; it does not use Spring AI or an LLM.
- The AI Engine can plan scenarios and analyze incidents, but must request banking actions through Banking's REST API and never change balances directly.
- The AI Engine's local Ollama model context is limited; prompts must enforce a strict context budget.
- Technical observability uses Prometheus, Grafana, Loki, Tempo, and the OpenTelemetry Collector.
- Local deployment is planned with Docker Compose; AWS ECS Fargate, RDS, and Terraform are the cloud target.

## Event contracts

Shared Avro schemas for the `banking.events` catalog are stored in [`contracts/`](contracts/). The contracts cover customer, account, payment, and transfer events and are the canonical source for producer and consumer implementations.

See [`AGENTS.md`](AGENTS.md) for the system-wide development rules and component responsibilities.
