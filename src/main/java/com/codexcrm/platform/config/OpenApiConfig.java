package com.codexcrm.platform.config;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;

@Configuration
public class OpenApiConfig {
    private static final String TENANT_HEADER_NAME = "X-Tenant-Id";
    private static final String TENANT_HEADER_REF = "TenantIdHeader";

    @Bean
    OpenAPI crmOpenApi() {
        return new OpenAPI()
                .components(new Components().addParameters(TENANT_HEADER_REF, tenantHeaderParameter()))
                .info(new Info()
                .title("Metadata Driven CRM Platform API")
                .version("0.1.0")
                .description("Tenant-scoped metadata, dynamic records, workflow, RBAC, audit, and events API"));
    }

    @Bean
    OpenApiCustomizer tenantHeaderCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(pathItem -> pathItem.readOperations().forEach(operation -> {
                boolean alreadyPresent = operation.getParameters() != null && operation.getParameters().stream()
                        .anyMatch(parameter -> TENANT_HEADER_NAME.equals(parameter.getName()));
                if (!alreadyPresent) {
                    operation.addParametersItem(new Parameter().$ref("#/components/parameters/" + TENANT_HEADER_REF));
                }
            }));
        };
    }

    private Parameter tenantHeaderParameter() {
        return new Parameter()
                .name(TENANT_HEADER_NAME)
                .in("header")
                .required(true)
                .description("Tenant identifier for multi-tenant requests")
                .example("43a55a78-ddde-4372-bc57-161cc8f0c28f")
                .schema(new StringSchema());
    }
}
