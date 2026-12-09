# Banking Platform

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
