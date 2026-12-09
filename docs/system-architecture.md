# System architecture

Cortex Bank consists of three independently deployed applications:

- **Banking Platform (`bank-demo`)** — Spring Boot, PostgreSQL, and Kafka. It owns customer, account, payment, transfer, and ledger operations, and publishes business events.
- **Observability Platform (`cortex-sentinel`)** — Spring Boot, PostgreSQL, and Kafka, with Redis planned for a later phase. It ingests events and telemetry, detects incidents using deterministic rules, and manages the incident lifecycle. It must not use Spring AI or any LLM for detection.
- **AI & Scenario Engine (`cortex-ai-engine`)** — Spring Boot, Spring AI, and PostgreSQL. It creates scenarios from natural language and analyzes incidents. It must never modify balances or execute banking operations directly; it requests those through the Banking REST API.

Banking and Observability are modular monoliths, not services split by module. The applications communicate synchronously through REST and asynchronously through Kafka.

Use these repository aliases consistently in Cortex Bank discussions:

- “context” refers to the central repository `cortex-bank-context`.
- “demo” refers to the Banking Platform repository `bank-demo`, not to the whole portfolio or the AI scenario demonstration.
- “engine” refers to the AI & Scenario Engine repository `cortex-ai-engine`.
- “sentinel” refers to the Observability Platform repository `cortex-sentinel`.
