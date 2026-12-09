# Cortex Bank Contracts

The published artifact `io.github.lizersaizcabeza:cortex-bank-contracts` is a versioned bundle of canonical contract files shared by the Cortex Bank applications. It contains resources only; it does not generate or provide Java model classes.

| Artifact path | Contract |
|---|---|
| `rest/openapi.yaml` | Banking REST API |
| `events/asyncapi.yaml` | Banking's `banking.events` Kafka channel and message catalog |
| `events/*.avsc` | Canonical Avro payload schemas referenced by AsyncAPI |

Consumers should pin a released version, resolve it from Maven Central, and extract the required resources locally for build plugins. Keep generated sources in the consuming application's build output. Maven publishing and signing steps are documented in [`RELEASING.md`](RELEASING.md).

The attached `-javadoc.jar` contains this README as a documentation placeholder because the artifact exposes resources rather than a Java API.
