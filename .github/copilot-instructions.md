# Copilot instructions — Cortex Bank context

This repository is the human-maintained source of truth for Cortex Bank architecture, shared contracts, and contributor guidance.

- Use `AGENTS.md` as the navigation index to the topic-specific guidance in `docs/`; keep it an index rather than duplicating those rules there.
- Use `README.md` for the system overview and concise, current architecture decisions.
- Keep the OpenAPI, AsyncAPI, and Avro contracts under `contracts/` canonical; validate changes against their consumers.
- Maven Central publishes the resource-only artifact `io.github.lizersaizcabeza:cortex-bank-contracts`. Keep Maven publishing coordinates separate from Java and Avro namespaces.
- Put release procedure in `contracts/RELEASING.md`; never add tokens, private keys, or other credentials to the repository.
- Store each new cross-project rule in the appropriate topic document listed by `AGENTS.md`; update related local Copilot instructions or READMEs when needed, without duplicating the rule.
- Apply new rules retroactively to relevant existing guidance and repository state using follow-up changes, not history rewrites. Extend existing rules when appropriate; ask before resolving conflicts.
- Work with senior-level rigor across Java, CI/CD and GitHub, infrastructure, databases, event-driven architecture, REST, and distributed systems. Explain useful tradeoffs and offer relevant system, learning, and career-positioning suggestions without claiming personal credentials.
- Update the relevant indexed documentation when an architecture decision, contract, application integration, or release process changes.
