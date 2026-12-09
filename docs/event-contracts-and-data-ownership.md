# Event contracts and data ownership

- Treat the OpenAPI and AsyncAPI documents and Avro schemas in [`../contracts/`](../contracts/) as shared contracts. Agree on and update a contract before implementing its provider, consumer, producer, or event handler.
- `cortex-bank-context/contracts/` is the canonical contract source for all applications and is packaged as the public Maven artifact `io.github.lizersaizcabeza:cortex-bank-contracts`. Use the artifact's immutable semantic version as the contract release and publish matching `contracts-vX.Y.Z` Git tags. Consuming applications pin the artifact version in their build and extract resources locally for plugins that need files. Resolve contracts from Maven Central or the local Maven cache; never fetch them from a mutable context branch. The Maven `groupId` is a publishing coordinate and does not dictate Java package or Avro namespace names.
- Preserve the common event envelope: `eventId`, `eventType`, `eventVersion`, `occurredAt`, `correlationId`, `producer`, and `data`.
- Encode monetary values in Avro events as decimal strings paired with an ISO 4217 currency code; never use binary floating-point types for financial amounts.
- Minimize event payloads and never include sensitive personal data such as identity-document numbers. Keep such data within its owning application; consumers should receive only the identifiers and metadata they need.
- Use `banking.events` for the banking event catalog. Partition events by their aggregate identifier (for example, `transferId` for transfers and `accountId` for account events).
- Banking must use the Transactional Outbox pattern: persist the domain change and event in the same PostgreSQL transaction, then publish asynchronously from the outbox.
- Each application owns its PostgreSQL schema. PostgreSQL is the primary store; Kafka is required. Redis is a later-phase addition, and MongoDB is not part of the architecture.
