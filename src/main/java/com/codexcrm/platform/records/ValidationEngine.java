package com.codexcrm.platform.records;

import com.codexcrm.platform.common.BusinessException;
import com.codexcrm.platform.metadata.FieldType;
import com.codexcrm.platform.metadata.MetadataDtos;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class ValidationEngine {
    private final ExpressionParser expressionParser = new SpelExpressionParser();

    public void validate(MetadataDtos.ObjectDefinition definition, Map<String, Object> payload) {
        Set<String> allowed = new HashSet<>();
        for (MetadataDtos.FieldDefinition field : definition.fields()) {
            allowed.add(field.fieldName());
            Object value = payload.get(field.fieldName());
            if (field.required() && (value == null || value.toString().isBlank())) {
                throw new BusinessException("FIELD_REQUIRED", "Missing required field: " + field.fieldName());
            }
            if (value != null) {
                validateType(field, value);
            }
        }
        payload.keySet().stream()
                .filter(fieldName -> !allowed.contains(fieldName))
                .findFirst()
                .ifPresent(fieldName -> {
                    throw new BusinessException("UNKNOWN_FIELD", "Field is not defined in metadata: " + fieldName);
                });

        for (MetadataDtos.ValidationRuleDefinition rule : definition.validationRules()) {
            StandardEvaluationContext context = new StandardEvaluationContext(payload);
            Boolean valid = expressionParser.parseExpression(rule.expression()).getValue(context, Boolean.class);
            if (Boolean.FALSE.equals(valid)) {
                throw new BusinessException("VALIDATION_RULE_FAILED", rule.errorMessage());
            }
        }
    }

    private void validateType(MetadataDtos.FieldDefinition field, Object value) {
        switch (field.fieldType()) {
            case TEXT, LONG_TEXT, EMAIL, URL, REFERENCE -> validateText(field, value);
            case NUMBER -> {
                if (!(value instanceof Number) && !isBigDecimal(value.toString())) {
                    throw new BusinessException("FIELD_TYPE_INVALID", field.fieldName() + " must be a number");
                }
            }
            case BOOLEAN -> {
                if (!(value instanceof Boolean)) {
                    throw new BusinessException("FIELD_TYPE_INVALID", field.fieldName() + " must be a boolean");
                }
            }
            case DATE -> parseDate(field, value);
            case DATETIME -> parseDateTime(field, value);
            case PICKLIST -> {
                validateText(field, value);
                if (!field.enumValues().isEmpty() && !field.enumValues().contains(value.toString())) {
                    throw new BusinessException("FIELD_VALUE_INVALID", field.fieldName() + " must be one of " + field.enumValues());
                }
            }
        }
    }

    private void validateText(MetadataDtos.FieldDefinition field, Object value) {
        if (!(value instanceof String)) {
            throw new BusinessException("FIELD_TYPE_INVALID", field.fieldName() + " must be text");
        }
        if (field.maxLength() != null && value.toString().length() > field.maxLength()) {
            throw new BusinessException("FIELD_LENGTH_INVALID", field.fieldName() + " exceeds max length " + field.maxLength());
        }
    }

    private boolean isBigDecimal(String value) {
        try {
            new BigDecimal(value);
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private void parseDate(MetadataDtos.FieldDefinition field, Object value) {
        try {
            LocalDate.parse(value.toString());
        } catch (RuntimeException exception) {
            throw new BusinessException("FIELD_TYPE_INVALID", field.fieldName() + " must be an ISO date");
        }
    }

    private void parseDateTime(MetadataDtos.FieldDefinition field, Object value) {
        try {
            Instant.parse(value.toString());
        } catch (RuntimeException exception) {
            throw new BusinessException("FIELD_TYPE_INVALID", field.fieldName() + " must be an ISO instant");
        }
    }
}
