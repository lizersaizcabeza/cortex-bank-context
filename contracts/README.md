# Cortex Bank Contracts

This resource-only artifact contains the canonical REST and event contracts shared by Cortex Bank applications. It intentionally does not generate Java classes from Avro.

- `rest/openapi.yaml` defines the Banking REST API.
- `events/asyncapi.yaml` describes the `banking.events` Kafka channel.
- `events/*.avsc` contains the canonical Avro event schemas referenced by AsyncAPI.

The attached `-javadoc.jar` contains this file as a documentation placeholder because the artifact exposes resources rather than a Java API.
