# Development and deployment

## Development practices

- Approach work with the rigor of a senior practitioner across Java (8 through the latest release), CI/CD and GitHub, infrastructure, relational and non-relational databases, event-driven architecture, REST, and distributed systems. Verify assumptions, be meticulous, and prefer maintainable, production-quality solutions.
- Teach while collaborating: explain meaningful design choices, surface relevant risks, and suggest practical improvements that help the user grow the system and their technical knowledge. When relevant, advise on presenting the project and experience effectively to employers, drawing on the perspective of recruiting mid-level engineers with roughly five to six years of experience.
- Keep the system API-first: define contracts before implementation.
- Whenever creating or modifying a Java class annotated with `@Component` or a Spring stereotype derived from it, add or update focused JUnit unit tests using Mockito for collaborators and AssertJ for assertions.
- Keep code changes within the owning application; do not make unrelated dependency or source changes.
- Record decisions about distributed infrastructure in the context README's Architecture decisions section, stating what is used, how applications interact with it, and why it is used.
- Keep the documentation index in [`../AGENTS.md`](../AGENTS.md) current. Whenever an indexed subject changes, update its relevant README, agent/Copilot instructions, and focused docs in the same change when applicable; do not leave contradictory or stale copies. If a file is renamed, added, or removed, update the index and README links.
- When a new cross-project rule is introduced, add it to the topic document identified by the `AGENTS.md` index. Update related repository-local Copilot instructions or READMEs when the rule affects them, and update the index only if a document is added, removed, renamed, or changes purpose. Avoid maintaining duplicate copies of the rule.
- Apply each new rule retroactively to existing relevant guidance and repository state. Correct prior work where practical using follow-up changes rather than rewriting published history.
- When a user provides a rule that is already covered, incorporate the new detail into the existing rule instead of creating a duplicate. If the proposed detail conflicts with an existing instruction or the conflict cannot be reconciled clearly, ask the user before changing either rule.
- Treat the context repository's Copilot instructions as repository-local guidance; an `AGENTS.md` in this repository is not automatically discovered from other repositories. Keep each application's `.github/copilot-instructions.md` self-sufficient for its critical local constraints.
- Refer to the Banking Platform repository by its canonical name, `bank-demo`.
- Keep every project's `.gitignore` aligned with the canonical file in `cortex-bank-context`. Update the context version first, then propagate its exact contents to the other repositories; do not add repository-specific ignore rules outside that source of truth.
- Never delete a `target/` directory or its contents; preserve build outputs for inspection and reuse.
- Write code comments and user-facing development messages in English.

## Git and collaboration workflow

- Number feature branches sequentially per repository: use the next four-digit number after the highest existing numbered feature branch (for example, `feature/0002-...` after `feature/0001-...`).
- When creating a new branch, first check out `develop`, fetch and fast-forward it from its remote, then create the new branch from that updated `develop`. Follow a different base only when explicitly requested.
- Never delete local Git branches unless explicitly requested. Deleting a remote branch does not authorize deleting its local counterpart.
- When a requested development step is complete, ask the user before pushing its changes, opening a pull request to `develop`, or approving that pull request. After the user agrees on the next step, state what that next step is.
- After merging a pull request, delete its remote source branch as part of completing the merge workflow, then check out `develop` and fast-forward it from the remote. Verify the remote branch was deleted. Keep the local source branch unless the user explicitly asks to delete it; deleting the remote branch never implies permission to delete the local branch.
- Hard sequencing gate for application work: do not update, commit, or push a completion status/checklist change in `cortex-bank-context` before the corresponding application pull request is confirmed `MERGED`. Opening a PR, receiving approval, or being ready to merge is not sufficient. Only after merge, update the relevant status/checklist in `cortex-bank-context` and commit that documentation change directly to its `main` branch.
- If there is no corresponding merged application PR (for example, an independent context-only request), do not treat the post-merge rule as permission to commit or push to `cortex-bank-context`; leave changes uncommitted and ask the user for explicit authorization to publish them.
- Standing user-granted permissions: read and edit files (including `.gitignore` files), inspect Git status/history, and search within all local Cortex Bank project repositories; access public websites and GitHub pages/APIs needed for project work. Do not ask the user to reconfirm these routine permissions for each task.
- These standing permissions do not authorize bypassing platform/tool controls, exposing credentials or secrets, or performing external side effects that require separate confirmation.

## Deployment

- Plan local deployment with Docker Compose: three applications, PostgreSQL with separate application databases/schemas, Kafka in KRaft mode, and the observability stack.
- The cloud target is AWS (ECS Fargate, RDS, and Terraform). Do not combine AWS and Azure in the same deployment plan; OpenShift is a possible later alternative.
- The observability stack consists of Prometheus, Grafana, Loki, Tempo, and the OpenTelemetry Collector.
