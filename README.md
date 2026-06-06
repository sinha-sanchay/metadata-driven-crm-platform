# Metadata Driven CRM Platform

## Overview

Metadata Driven CRM Platform is a backend CRM-style application for modeling business data at runtime instead of hard-coding tables and screens for every entity. The project addresses a common enterprise problem: different customers need different objects, fields, and validation rules, but the core platform should remain stable.

This repository uses a metadata-driven architecture inspired by enterprise CRM platforms. Tenants own their own metadata definitions, those definitions describe objects and fields, and the application stores records dynamically against the active object schema.

## Architecture

Tenant
↓
Metadata Objects
↓
Metadata Fields
↓
Dynamic Records

## Features

Only the following behavior is verified in this repository:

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

## Technology Stack

- Java 21
- Spring Boot 3
- Spring Data JPA
- H2 Database (local profile)
- PostgreSQL (production profile)
- OpenAPI / Swagger
- Maven

## API Endpoints

### Tenant APIs

- `POST /tenants`

### Metadata APIs

- `POST /metadata/objects`
- `GET /metadata/objects`
- `POST /metadata/objects/{objectName}/fields`

### Record APIs

- `POST /objects/{objectName}/records`
- `GET /objects/{objectName}/records`
- `PUT /objects/{objectName}/records/{id}`

## Running Locally

### Start Application

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Swagger

Open Swagger UI at:

[http://localhost:{port}/swagger-ui/index.html](http://localhost:%7Bport%7D/swagger-ui/index.html)

## Example Flow

1. Create Tenant
2. Create Metadata Object
3. Add Fields
4. Create Dynamic Record

### 1. Create Tenant

Request:

```json
{
	"name": "Sinha Corp"
}
```

Response:

```json
{
	"id": "ed62d3b8-88fe-41aa-9afe-7f9cce81b426",
	"name": "Sinha Corp",
	"createdAt": "2026-06-05T21:38:12.377163900Z"
}
```

### 2. Create Metadata Object

Request:

```json
{
	"objectName": "AccountLocal",
	"label": "Account Local",
	"description": "Local test object",
	"fields": [
		{
			"fieldName": "name",
			"label": "Name",
			"fieldType": "TEXT",
			"required": true,
			"indexed": false,
			"uniqueValue": false,
			"maxLength": 120,
			"enumValues": []
		}
	]
}
```

Response:

```json
{
	"id": "...",
	"objectName": "AccountLocal",
	"label": "Account Local",
	"description": "Local test object",
	"version": 1,
	"fields": [
		{
			"id": "...",
			"fieldName": "name",
			"label": "Name",
			"fieldType": "TEXT",
			"required": true,
			"indexed": false,
			"uniqueValue": false,
			"maxLength": 120,
			"enumValues": []
		}
	],
	"validationRules": []
}
```

### 3. Add Fields

Request:

```json
{
	"fieldName": "industry",
	"label": "Industry",
	"fieldType": "TEXT",
	"required": false,
	"indexed": false,
	"uniqueValue": false,
	"maxLength": 80,
	"enumValues": []
}
```

### 4. Create Dynamic Record

Request:

```json
{
	"fields": {
		"name": "Acme Local"
	}
}
```

Response:

```json
{
	"id": "38d7957e-7621-4533-ba91-45...",
	"objectName": "AccountLocal",
	"metadataVersion": 1,
	"fields": {
		"name": "Acme Local"
	},
	"createdAt": "2026-06-06T03:12:51.425Z",
	"updatedAt": "2026-06-06T03:12:51.425Z"
}
```

## Project Structure

- `audit` - audit logging and audit record persistence.
- `config` - Spring configuration such as security, caching, and OpenAPI setup.
- `events` - domain event publishing and consuming infrastructure.
- `metadata` - metadata objects, fields, validation rules, and metadata service layer.
- `records` - dynamic record persistence, validation, and record APIs.
- `security` - permission model and authorization support.
- `tenant` - tenant entity, repository, service, controller, and tenant context handling.
- `workflow` - workflow domain model and action handling support.
- `common` - shared exceptions, error handling, and cross-cutting helpers.
- `user` - tenant user persistence and APIs.

## Future Enhancements

The following are future work items only:

- Workflow execution verification
- Redis caching
- Kafka event streaming
- Docker deployment
- Cloud deployment

## Screenshots

Add Swagger screenshots here later:

- Swagger UI home
- Tenant API example
- Metadata API example
- Record API example

## Resume Highlights

- Built a multi-tenant metadata-driven CRM backend with tenant-scoped APIs and dynamic object modeling.
- Implemented runtime metadata creation and dynamic record persistence on top of Spring Boot and JPA.
- Delivered a local development profile with H2 and Swagger/OpenAPI documentation for rapid API testing.
- Designed a backend architecture inspired by enterprise CRM platforms with clean package separation and tenant context enforcement.
