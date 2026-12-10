# Cortex Bank Documentation Index

This file is a navigation index, not the source of system rules. Read the relevant topic document below for guidance. Repository-specific Copilot instructions are not automatically loaded across repositories; application repositories keep their critical local constraints in their own `.github/copilot-instructions.md`.

## System guidance

| Document | Purpose | Update when |
|---|---|---|
| [System architecture](docs/system-architecture.md) | Application responsibilities, repository naming, and system boundaries | Application ownership or system structure changes |
| [Communication and Kafka](docs/communication-and-kafka.md) | REST/Kafka interactions, topics, feedback-loop prevention, and DLQs | Communication patterns, topics, or consumer behavior change |
| [Event contracts and data ownership](docs/event-contracts-and-data-ownership.md) | Canonical contracts, event rules, storage ownership, and shared infrastructure | Contract, event, data ownership, or infrastructure decisions change |
| [Banking Platform](docs/banking-platform.md) | Banking domain and API constraints | Banking behavior or boundaries change |
| [Observability Platform](docs/observability-platform.md) | Detection and incident-management constraints | Observability behavior or boundaries change |
| [AI & Scenario Engine](docs/ai-scenario-engine.md) | Scenario, analysis, context-budget, and Banking API constraints | AI Engine behavior or boundaries change |
| [Development and deployment](docs/development-and-deployment.md) | Contributor workflow, technical quality, mentoring, rule maintenance, and deployment guidance | Development, documentation, mentoring, retroactive rule application, rule placement or conflict handling, or deployment practices change |
| [Roadmap context](docs/roadmap-context.md) | Planned implementation sequence and phase assumptions | Project roadmap or phase assumptions change |

## Central repository references

| File | Purpose | Update when |
|---|---|---|
| [`README.md`](README.md) | Human-facing system overview and concise architecture decisions | Applications, communication, infrastructure choices, or release coordinates change |
| [`.github/copilot-instructions.md`](.github/copilot-instructions.md) | Copilot guidance for maintaining this context repository | Context-repository workflow, collaboration guidance, rule maintenance, or contract-maintenance practices change |
| [`contracts/README.md`](contracts/README.md) | Contents and intended use of the published contract artifact | Artifact contents or consumer expectations change |
| [`contracts/RELEASING.md`](contracts/RELEASING.md) | Operational release and publication procedure | Maven Central or signing/release workflow changes |

## Application documentation

| File | Purpose | Update when |
|---|---|---|
| `bank-demo/.github/copilot-instructions.md` | Banking-specific Copilot constraints | Banking ownership, contract consumption, or development constraints change |
| `bank-demo/README.md` | Banking onboarding, build/test entry points, configuration, and status | Banking capabilities, setup, dependencies, or status change |
| `bank-demo/docs/event-catalog.md` | Human-readable event families, purpose, and partitioning overview | Banking event catalog or routing/partitioning changes |
| `cortex-sentinel/.github/copilot-instructions.md` | Observability-specific Copilot constraints | Detection, event-consumption, or incident-management constraints change |
| `cortex-sentinel/README.md` | Observability onboarding, setup, and implementation status | Observability capabilities, setup, dependencies, or status change |
| `cortex-ai-engine/.github/copilot-instructions.md` | AI Engine-specific Copilot constraints | AI, context-budget, or Banking-operation boundaries change |
| `cortex-ai-engine/README.md` | AI Engine onboarding, setup, and implementation status | AI capabilities, setup, dependencies, or status change |

Keep this index current whenever an indexed file is added, removed, renamed, or changes purpose.
