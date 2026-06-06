package com.codexcrm.platform.metadata;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public final class MetadataDtos {
    private MetadataDtos() {
    }

    public record FieldRequest(
            @NotBlank String fieldName,
            @NotBlank String label,
            @NotNull FieldType fieldType,
            boolean required,
            boolean indexed,
            boolean uniqueValue,
            Integer maxLength,
            List<String> enumValues
    ) {
    }

    public record ObjectRequest(
            @NotBlank String objectName,
            @NotBlank String label,
            String description,
            @NotEmpty @Valid List<FieldRequest> fields
    ) {
    }

    public record ValidationRuleRequest(
            @NotBlank String name,
            @NotBlank String expression,
            @NotBlank String errorMessage
    ) {
    }

    public record FieldDefinition(
            UUID id,
            String fieldName,
            String label,
            FieldType fieldType,
            boolean required,
            boolean indexed,
            boolean uniqueValue,
            Integer maxLength,
            List<String> enumValues
    ) {
    }

    public record ValidationRuleDefinition(
            UUID id,
            String name,
            String expression,
            String errorMessage
    ) {
    }

    public record ObjectDefinition(
            UUID id,
            String objectName,
            String label,
            String description,
            int version,
            List<FieldDefinition> fields,
            List<ValidationRuleDefinition> validationRules
    ) {
    }
}
