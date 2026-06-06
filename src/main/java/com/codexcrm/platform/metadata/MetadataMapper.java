package com.codexcrm.platform.metadata;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MetadataMapper {
    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;

    public MetadataMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    MetadataFieldEntity toField(MetadataDtos.FieldRequest request) {
        MetadataFieldEntity field = new MetadataFieldEntity();
        field.setFieldName(request.fieldName());
        field.setLabel(request.label());
        field.setFieldType(request.fieldType());
        field.setRequired(request.required());
        field.setIndexed(request.indexed());
        field.setUniqueValue(request.uniqueValue());
        field.setMaxLength(request.maxLength());
        field.setEnumValues(writeNullable(request.enumValues()));
        return field;
    }

    MetadataDtos.FieldDefinition toDefinition(MetadataFieldEntity field) {
        return new MetadataDtos.FieldDefinition(
                field.getId(),
                field.getFieldName(),
                field.getLabel(),
                field.getFieldType(),
                field.isRequired(),
                field.isIndexed(),
                field.isUniqueValue(),
                field.getMaxLength(),
                readStringList(field.getEnumValues()));
    }

    String writeNullable(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize metadata JSON", exception);
        }
    }

    List<String> readStringList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to deserialize metadata JSON", exception);
        }
    }
}
