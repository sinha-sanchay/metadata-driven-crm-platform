# Metadata Driven CRM Platform

This folder documents the public, verified scope of the repository.

## What Is Verified

- Multi-tenant architecture
- Tenant creation API
- Tenant context enforcement using `X-Tenant-Id`
- Metadata object creation
- Dynamic field definitions
- Dynamic record creation
- Spring Boot REST APIs
- H2 local development profile
- Swagger/OpenAPI integration
- JPA persistence layer

## What Is Not Claimed Here

This repository also contains code for workflows, events, cache, and cloud-oriented infrastructure, but those areas are not documented here as verified production behavior.

## Repository Structure

```text
src/main/java/com/codexcrm/platform
  audit       Audit persistence and record capture
  common      Shared error handling and API helpers
  config      Spring configuration and OpenAPI setup
  events      Domain event infrastructure
  metadata    Metadata object and field services
  records     Dynamic record APIs and persistence
  security    Permission checks and authorization support
  tenant      Tenant context and tenant APIs
  workflow    Workflow domain model and handlers
```
