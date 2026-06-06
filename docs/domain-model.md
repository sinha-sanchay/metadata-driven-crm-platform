# Domain Model

## Verified Data Model

```mermaid
erDiagram
  TENANTS ||--o{ METADATA_OBJECTS : owns
  TENANTS ||--o{ DYNAMIC_RECORDS : stores
  METADATA_OBJECTS ||--o{ METADATA_FIELDS : has
  METADATA_OBJECTS ||--o{ VALIDATION_RULES : validates
```

## Table Summary

`tenants`: tenant boundary and root ownership entity used by the local and public APIs.

`metadata_objects`: versioned custom object definitions.

`metadata_fields`: field definitions for an object version.

`validation_rules`: metadata expressions that support record validation.

`dynamic_records`: tenant records stored dynamically against the active object definition.

## SQL Schema

The executable schema is in `src/main/resources/db/migration/V1__platform_schema.sql`. The local H2 profile uses Hibernate DDL generation for verified local development.
