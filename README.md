# Sillage

Sillage is a telemetry platform for collecting, processing, and visualizing measurement data.

This Maven project contains the initial port of the device API to Java 27. The [development plan](development_plan.md) and [target architecture](target_architecture.md) describe the next steps.

- [datamodel](datamodel/pom.xml) contains the types and utilities used by the gateway and its nested models. It preserves the Java packages and Spring Data MongoDB mappings used by v1 documents.
- [device-gateway](apis/device-gateway/pom.xml) carries over the device endpoints, filters, and services from CIMA v1. It includes the device protocol library and MongoDB initialization. Maven builds both modules without a private artifact registry.

Sillage is a monorepo. Each module has its own POM. To build the gateway and its dependencies from the repository root, run `mvn -pl apis/device-gateway -am package`.

## Build and run

From the repository root, use JDK 27 and Maven 3.9 or later.

```sh
mvn clean package
java -jar apis/device-gateway/target/device-gateway-0.1.0-SNAPSHOT.jar
```

Set `DATALOGGER_USER`, `DATALOGGER_PWD`, `MONNIT_USER`, `MONNIT_PWD`, `APIPOST_USER`, and `APIPOST_PWD` before starting the gateway. By default, it listens on port 8081 and expects MongoDB at `mongodb://localhost:27017/cigma`. Use `SPRING_MONGODB_URI` to point to a dedicated test database. The `prod` profile uses port 8080 and the existing `APP_USER`, `APP_PASSWORD`, and `MONGODB_DBURI` variables. The gateway checks MongoDB collections and creates indexes on startup.

The gateway uses Jackson 2 with Spring Boot 4 to preserve the existing serializers and HTTP message conversion. The startup test stubs MongoDB initialization. End-to-end verification with MongoDB should cover reading v1 documents, receiving a representative batch, and processing it with CIGATE v1.

## Ingestion and retries

Device endpoints accept existing payload formats. Senders with a stable batch identifier can provide the optional `Idempotency-Key` header. Retrying with the same key, payload, and sequence reuses the original frame. Reusing the key with a different payload or sequence returns HTTP 409. Keys are scoped by protocol and source. For dataloggers, the source is the hardware identifier. Frame identifiers starting with `ingest:` are reserved for submissions with an idempotency key.

The optional `X-Sequence` header carries a non-negative integer assigned by the sender. The gateway stores it in the frame and includes it in the ingestion envelope. Batches that contain readings from multiple sensors will need to be split before per-sensor ordering can be applied. `FrameIngestionService` handles admission into MongoDB and provides the immutable envelope for the planned Restate integration. The Weather endpoints were removed from the v2 gateway.
