# AI & Scenario Engine

- Use Spring AI for natural-language scenario generation and incident analysis.
- Never modify banking balances or accounts, or execute banking operations directly; request them through Banking's REST API.
- Use REST to query Observability incidents; define endpoint contracts before implementing them.
- Consume `ai.analysis.requests` and publish results to `ai.analysis.results`.
- Respect the limited context window of local Ollama models by enforcing a strict prompt `contextBudget`.
