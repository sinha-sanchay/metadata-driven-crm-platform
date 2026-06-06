# System Design

## Verified Architecture

```mermaid
flowchart LR
  Client["Client / Integration"] --> Api["Spring Boot REST API"]
  Api --> Tenant["Tenant Context via X-Tenant-Id"]
  Tenant --> Metadata["Metadata Objects & Fields"]
  Tenant --> Records["Dynamic Records"]
  Metadata --> Db["JPA Persistence"]
  Records --> Db
  Api --> Swagger["OpenAPI / Swagger UI"]
```

## Local Design

The verified implementation uses tenant-scoped APIs, metadata-driven object definitions, and dynamic records backed by JPA. In the local profile, H2 is used so the application can run without external infrastructure.

## Tenant Isolation Strategy

- `X-Tenant-Id` is read from the request and used as the tenant context.
- Tenant-owned data is stored with a tenant identifier.
- Repositories query by tenant id.

## Metadata and Records

- Metadata objects define the shape of data at runtime.
- Metadata fields define validation and field characteristics.
- Dynamic records store field values for the active object definition.

## Future Work

The repository contains additional code for workflows, events, caching, and deployment, but those areas are not documented here as verified runtime behavior.
