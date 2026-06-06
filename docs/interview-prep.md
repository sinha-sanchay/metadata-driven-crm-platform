# Interview Preparation

Use this section to explain only what is verified in the repository.

## Metadata-Driven Architecture

- Tenants define custom objects at runtime.
- Metadata fields determine the shape of each object.
- Dynamic records are persisted through JPA instead of hard-coded entity classes.

## Dynamic Records

- Records are stored for a tenant and an object name.
- The local profile uses H2 for fast development.
- Validation is driven by the active metadata definition.

## Tenant Isolation

- Requests include `X-Tenant-Id`.
- The tenant context is read from the request and used by the service layer.
- Repositories query by tenant id.

## Swagger and APIs

- Swagger/OpenAPI is available for testing the verified REST endpoints.
- The tenant header is documented globally in Swagger.

## Future Questions

If asked about Kafka, Redis, workflows, or cloud deployment, present those as future enhancements unless they have been separately verified.
