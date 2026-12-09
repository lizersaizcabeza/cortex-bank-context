# Cortex Bank — Agent Instructions

This file is the system-wide source of truth for contributors and coding agents working in any Cortex Bank repository. Apply these rules in addition to repository-specific instructions.

## System architecture

Cortex Bank consists of three independently deployed applications:

- **Banking Platform (`bank-demo`)** — Spring Boot, PostgreSQL, and Kafka. It owns customer, account, payment, transfer, and ledger operations, and publishes business events.
- **Observability Platform (`cortex-sentinel`)** — Spring Boot, PostgreSQL, and Kafka, with Redis planned for a later phase. It ingests events and telemetry, detects incidents using deterministic rules, and manages the incident lifecycle. It must not use Spring AI or any LLM for detection.
- **AI & Scenario Engine (`cortex-ai-engine`)** — Spring Boot, Spring AI, and PostgreSQL. It creates scenarios from natural language and analyzes incidents. It must never modify balances or execute banking operations directly; request those through the Banking REST API.

Banking and Observability are modular monoliths, not microservices split by module. Applications communicate synchronously through REST and asynchronously through Kafka.

Use these repository aliases consistently in Cortex Bank discussions:

- “context” refers to the central repository `cortex-bank-context`.
- “demo” refers to the Banking Platform repository `bank-demo`, not to the whole portfolio or the AI scenario demonstration.
- “engine” refers to the AI & Scenario Engine repository `cortex-ai-engine`.
- “sentinel” refers to the Observability Platform repository `cortex-sentinel`.

## Communication and Kafka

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

## Event contracts and data ownership

- Treat the OpenAPI and AsyncAPI documents and Avro schemas in `contracts/` as shared contracts. Agree on and update a contract before implementing its provider, consumer, producer, or event handler.
- `cortex-bank-context/contracts/` is the canonical contract source for all applications and is packaged as the public Maven artifact `io.github.lizersaizcabeza:cortex-bank-contracts`. Use the artifact's immutable semantic version as the contract release and publish matching `contracts-vX.Y.Z` Git tags. Consuming applications pin the artifact version in their build and extract resources locally for plugins that need files. Resolve contracts from Maven Central or the local Maven cache; never fetch them from a mutable context branch. The Maven `groupId` is a publishing coordinate and does not dictate Java package or Avro namespace names.
- Preserve the common event envelope: `eventId`, `eventType`, `eventVersion`, `occurredAt`, `correlationId`, `producer`, and `data`.
- Encode monetary values in Avro events as decimal strings paired with an ISO 4217 currency code; never use binary floating-point types for financial amounts.
- Minimize event payloads and never include sensitive personal data such as identity-document numbers. Keep such data within its owning application; consumers should receive only the identifiers and metadata they need.
- Use `banking.events` for the banking event catalog. Partition events by their aggregate identifier (for example, `transferId` for transfers and `accountId` for account events).
- Banking must use the Transactional Outbox pattern: persist the domain change and event in the same PostgreSQL transaction, then publish asynchronously from the outbox.
- Each application owns its PostgreSQL schema. PostgreSQL is the primary store; Kafka is required. Redis is a later-phase addition, and MongoDB is not part of the architecture.

## Component-specific rules

### Banking Platform

- Simulate realistic customer, account, payment, transfer, and ledger behavior.
- Keep the Banking demo focused on two primary operation use-case families: payments (authorization followed by capture) and transfers between accounts. Payment/account queries support these workflows; customer and account records are baseline data, and the ledger remains internal. Scenario planning and orchestration belong to the AI & Scenario Engine.
- Payment authorization reserves available funds without immediately debiting the booked balance. Capture normally settles the full authorized amount; a lower final amount may be captured when the charge is variable, releasing the unused reservation. Define reservation expiry/release behavior and persist reservations before implementing this flow.
- Treat customer and account records as pre-provisioned baseline data: they have internal query-only repository access and are not exposed through REST.
- Do not allow an account to close with a non-zero balance or reopen after closure.
- Expose payment and transfer domain operations through REST, with reads as appropriate; do not provide generic edit or delete operations for recorded transactions. Keep the ledger internal with no REST API.
- Process each transfer synchronously in its REST request and return a completed or rejected business outcome. Persist the operation outcome and its outbox event atomically; on success, also commit balance changes and ledger entries in that transaction. A rejected transfer does not move funds.
- Model identity-bearing concepts as entity classes that enforce their own invariants and state transitions; use records for immutable value objects. Use services to coordinate behavior across entities and factories for complex creation.
- Publish domain events through the Transactional Outbox, serialized according to the shared Avro contracts.
- Do not perform synchronous operations requested by the AI Engine except through the proper REST API.

### Observability Platform

- Make detection rules deterministic and reproducible, with explicit thresholds and time windows.
- Consume business events from `banking.events` and telemetry to detect incidents.
- Manage incident creation, updates, grouping, and closure.
- Provide REST incident queries for the AI Engine; define endpoint contracts before implementing them.
- Do not use Spring AI or an LLM in this service.

### AI & Scenario Engine

- Use Spring AI for natural-language scenario generation and incident analysis.
- Never modify banking balances or accounts, or execute banking operations directly; request them through Banking's REST API.
- Use REST to query Observability incidents; define endpoint contracts before implementing them.
- Consume `ai.analysis.requests` and publish results to `ai.analysis.results`.
- Respect the limited context window of local Ollama models by enforcing a strict prompt `contextBudget`.

## Development and deployment

- Keep the system API-first: define contracts before implementation.
- Whenever creating or modifying a Java class annotated with `@Component` or a Spring stereotype derived from it, add or update focused JUnit unit tests using Mockito for collaborators and AssertJ for assertions.
- Keep code changes within the owning application; do not make unrelated dependency or source changes.
- Record decisions about distributed infrastructure in the context README's Architecture decisions section, stating what is used, how applications interact with it, and why it is used.
- Refer to the Banking Platform repository by its canonical name, `bank-demo`.
- Keep every project's `.gitignore` aligned with the canonical file in `cortex-bank-context`. Update the context version first, then propagate its exact contents to the other repositories; do not add repository-specific ignore rules outside that source of truth.
- Never delete a `target/` directory or its contents; preserve build outputs for inspection and reuse.
- Number feature branches sequentially per repository: use the next four-digit number after the highest existing numbered feature branch (for example, `feature/0002-...` after `feature/0001-...`).
- When creating a new branch, first check out `develop`, fetch and fast-forward it from its remote, then create the new branch from that updated `develop`. Follow a different base only when explicitly requested.
- Never delete local Git branches unless explicitly requested. Deleting a remote branch does not authorize deleting its local counterpart.
- When a requested development step is complete, ask the user before pushing its changes, opening a pull request to `develop`, or approving that pull request. After the user agrees on the next step, state what that next step is.
- After a pull request is merged, delete its remote source branch, then check out `develop` and fast-forward it from the remote. Keep the local source branch unless the user explicitly asks to delete it.
- Hard sequencing gate for application work: do not update, commit, or push a completion status/checklist change in `cortex-bank-context` before the corresponding application pull request is confirmed `MERGED`. Opening a PR, receiving approval, or being ready to merge is not sufficient. Only after merge, update the relevant status/checklist in `cortex-bank-context` and commit that documentation change directly to its `main` branch.
- If there is no corresponding merged application PR (for example, an independent context-only request), do not treat the post-merge rule as permission to commit or push to `cortex-bank-context`; leave changes uncommitted and ask the user for explicit authorization to publish them.
- Standing user-granted permissions: read and edit files (including `.gitignore` files), inspect Git status/history, and search within all local Cortex Bank project repositories; access public websites and GitHub pages/APIs needed for project work. Do not ask the user to reconfirm these routine permissions for each task.
- These standing permissions do not authorize bypassing platform/tool controls, exposing credentials or secrets, or performing external side effects that require separate confirmation.
- Write code comments and user-facing development messages in English.
- Plan local deployment with Docker Compose: three applications, PostgreSQL with separate application databases/schemas, Kafka in KRaft mode, and the observability stack.
- The cloud target is AWS (ECS Fargate, RDS, and Terraform). Do not combine AWS and Azure in the same deployment plan; OpenShift is a possible later alternative.
- The observability stack consists of Prometheus, Grafana, Loki, Tempo, and the OpenTelemetry Collector.

## Roadmap context

The planned sequence is Banking events and Outbox, Kafka integration, Observability, AI & Scenario Engine, full technical observability, and cloud deployment. Avoid assuming that later-phase components such as Redis are already available.
