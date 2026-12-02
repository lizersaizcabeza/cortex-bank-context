# CONTEXTO DE APLICACIÓN — PROYECTO BANCARIO (BANK-DEMO)
# Propósito: Definir la arquitectura, el estado actual y los contratos del sistema bancario
# compuesto por tres aplicaciones distribuidas. Este documento es la fuente de verdad del proyecto.

## 1. VISIÓN GENERAL Y DECISIONES ARQUITECTÓNICAS
Proyecto: Plataforma bancaria distribuida compuesta por tres aplicaciones desplegables.
Enfoque: API-First.
Topología: Tres aplicaciones que se comunican por REST (síncrono) y Kafka (asíncrono).
Decisión clave: Banking y Observability son monolitos modulares, NO microservicios por módulo. Las tres aplicaciones sí se comunican como componentes distribuidos.

## 2. LAS TRES APLICACIONES DEL SISTEMA

### 01 · Banking Platform
- Stack: Spring Boot, PostgreSQL, Kafka.
- Módulos: Customer Management, Account Management, Payment Processing, Transfer Processing, Ledger.
- Patrón: Transactional Outbox (la operación y el evento se guardan en la misma transacción PostgreSQL, luego un publicador lee el outbox y publica en Kafka).
- Responsabilidad: Simular el negocio, ejecutar operaciones, publicar eventos.

### 02 · Observability Platform
- Stack: Spring Boot, PostgreSQL, Kafka, Redis (fase 2).
- Módulos: Source & Application Management, Event Ingestion, Event Processing, Incident Detection, Incident Management, Notification Management.
- Responsabilidad: Ingesta, detección determinista (reglas, umbrales, ventanas temporales), gestión del ciclo de vida de incidencias.
- Regla: NO usa Spring AI. La detección debe ser reproducible.

### 03 · AI & Scenario Engine
- Stack: Spring Boot, Spring AI, PostgreSQL.
- Módulos: Scenario Management, Scenario Execution, AI Scenario Planner, Incident Analysis, Knowledge Retrieval.
- Responsabilidad: Generar escenarios desde lenguaje natural, analizar incidencias.
- Regla: NO modifica saldos ni ejecuta operaciones bancarias directamente. Solicita operaciones vía REST a Banking.

## 3. COMUNICACIÓN ENTRE APLICACIONES
Matriz de comunicación:
| Origen | Destino | Canal | Propósito |
|---|---|---|---|
| AI Engine | Banking | REST | Ejecutar operaciones de escenarios |
| AI Engine | Observability | REST | Consultar incidencias |
| Banking | Observability | Kafka | Publicar eventos bancarios |
| Banking | Observability | OTEL/Kafka | Telemetría |
| Observability | AI Engine | Kafka | Solicitar análisis de incidencias |
| AI Engine | Observability | Kafka | Publicar resultados del análisis |

## 4. TOPICS DE KAFKA
- banking.events (Eventos de negocio)
- observability.logs (Logs estructurados)
- observability.incidents (Incidencias detectadas y actualizadas)
- ai.analysis.requests (Solicitudes de análisis)
- ai.analysis.results (Resultados de análisis)
- ai.scenarios.commands (Comandos de ejecución de escenarios)
*(DLQ se incorporará al implementar consumidores)*

## 5. PERSISTENCIA
- PostgreSQL: Base principal. Esquemas separados por aplicación (ownership claro). JSONB para eventos variables.
- Kafka: Imprescindible.
- Redis: Fase 2 (caché, rate limiting, deduplicación).
- MongoDB: ELIMINADO de la arquitectura.

## 6. OBSERVABILIDAD TÉCNICA
Prometheus (métricas), Grafana (dashboards), Loki (logs), Tempo (trazas), OpenTelemetry Collector.

## 7. DESPLIEGUE
- Local: Docker Compose (3 apps, 1 PostgreSQL con bases separadas, 1 Kafka KRaft, stack de observabilidad).
- Cloud: AWS (ECS Fargate, RDS, Terraform). NO AWS+Azure simultáneo. OpenShift: alternativa posterior.

## 8. ROADMAP
Fase 1: Banking Platform (eventos + Outbox)
Fase 2: Kafka e integración
Fase 3: Observability Platform
Fase 4: AI & Scenario Engine
Fase 5: Observabilidad completa
Fase 6: Cloud

## 9. CONTRATOS DE EVENTOS (API-FIRST)

### Envelope Común
{
  "eventId": "uuid",
  "eventType": "TransferCompleted",
  "eventVersion": "1.0",
  "occurredAt": "2026-11-28T10:15:30Z",
  "correlationId": "uuid",
  "producer": "banking-platform",
  "data": {}
}

### Catálogo de Eventos (banking.events)
| Evento | Módulo | Consumidores | Clave de Partición |
|---|---|---|---|
| CustomerCreated | Customer | Observability | customerId |
| CustomerUpdated | Customer | Observability | customerId |
| AccountOpened | Account | Observability | accountId |
| AccountStatusChanged | Account | Observability | accountId |
| PaymentAuthorized | Payment | Observability | paymentId |
| PaymentRejected | Payment | Observability, AI Engine | paymentId |
| PaymentCaptured | Payment | Observability | paymentId |
| TransferRequested | Transfer | Observability | transferId |
| TransferCompleted | Transfer | Observability, AI Engine | transferId |
| TransferRejected | Transfer | Observability, AI Engine | transferId |

## 10. ESTADO ACTUAL DEL REPOSITORIO Y CÓDIGO (VERIFICADO)

### Repositorio
URL: https://github.com/lizersaizcabeza/bank-demo
Rama por defecto: main. Rama de integración: develop.
Ramas locales conservadas: feature/0002-avro-schema-and-dependencies (PR #3 integrada en develop), feature/0003-banking-domain-api (PR #4 integrada en develop) y feature/0004-postgres-persistence-repositories (PR #5 integrada en develop).

### Estructura actual
- pom.xml: Spring Boot 3.4.0, Java 21, dependencias de Web, Kafka, Avro 1.11.4, Spring Data JPA, PostgreSQL, Flyway y avro-maven-plugin configurado.
- src/main/avro/: Copias de los esquemas Avro canónicos de cortex-bank-context/contracts/.
- src/main/java/com/cortexbank/banking/domain/: Modelo puro de dominio y puertos de repositorio.
- src/main/java/com/cortexbank/banking/persistence/: Entidades JPA, repositorios Spring Data y adaptadores que mantienen el dominio separado de la persistencia.
- src/main/resources/db/migration/: Migraciones versionadas de Flyway; Hibernate valida el esquema y no lo genera.
- src/test/java/com/cortexbank/banking/: Pruebas unitarias de dominio y adaptadores, más integración JPA/Flyway con H2 en modo PostgreSQL.
- docs/: architecture.md, event-catalog.md, asyncapi.yaml.
- README.md: Actualizado con la visión API-First.
- LICENSE: Apache 2.0.

### ¿Qué se ha hecho y qué falta?
- [x] Diseño de arquitectura y catálogo de eventos.
- [x] Creación de documentación en docs/ y README.md.
- [x] Configuración de Maven con Avro (pom.xml).
- [x] Esquemas Avro para todos los eventos del catálogo, mantenidos canónicamente en cortex-bank-context/contracts/ y copiados a src/main/avro/.
- [x] Ejecutar mvn clean compile en feature/0002-avro-schema-and-dependencies y verificar que Avro genera y compila las clases Java.
- [x] Integrar los contratos y la configuración Avro en develop mediante la PR #3.
- [x] Crear el modelo Java puro de dominio (entidades con identidad e invariantes y records para value objects) y verificarlo con 11 pruebas JUnit mediante la PR #4.
- [x] Implementar mappings JPA, puertos y adaptadores de repositorio, migración Flyway y configuración PostgreSQL; integrado en develop mediante la PR #5. Las pruebas (22) se ejecutaron con H2 en modo PostgreSQL, no contra un servidor PostgreSQL real.
- [ ] Definir y revisar el contrato OpenAPI para las operaciones REST de pagos y transferencias antes de implementar servicios/controladores.
- [ ] Implementar los servicios de aplicación, la API REST conforme al contrato OpenAPI y el Transactional Outbox dentro de la misma transacción de cada operación.

## 11. RIESGOS IDENTIFICADOS (PENDIENTES DE DECISIÓN)
- R1 (Contrato frágil): Los contratos Avro canónicos se mantienen en cortex-bank-context/contracts/; cada aplicación copia solo los esquemas que consume.
- R2 (Detección sin ventanas): Las reglas necesitan ventana temporal explícita (1m, 5m, 1h) y estado. Recomendado: procesador en memoria + persistencia PostgreSQL.
- R3 (Bucle AI Engine): Evitar que Observability consuma los resultados de análisis y re-dispare análisis. Filtrar por analysisType.
- R4 (Proveedor AI Engine): Decidir si usa Ollama local (requiere contexto acotado) o proveedor cloud.
- R5 (Stack observabilidad pesado): Empezar con Prometheus + Grafana, añadir Loki y Tempo en Fase 5.

## 12. REGLAS PARA EL DESARROLLO DEL SISTEMA
- Enfoque API-First: definir y revisar contratos OpenAPI antes de implementar servicios/controladores REST; definir contratos Avro antes de implementar productores/consumidores.
- No tocar pom.xml ni src/ sin justificación.
- Idempotencia: Si un archivo ya existe y es correcto, no reescribirlo.
- Los comandos de Git (add, commit, push) deben hacerse en un paso separado del de escritura de archivos para no saturar el contexto del agente local.
- Todos los mensajes y comentarios del código deben estar en inglés (estándar de la industria).
- La IA no ejecuta operaciones bancarias; solo solicita escenarios.