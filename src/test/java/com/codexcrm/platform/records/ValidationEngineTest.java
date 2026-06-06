package com.codexcrm.platform.records;

import com.codexcrm.platform.common.BusinessException;
import com.codexcrm.platform.metadata.FieldType;
import com.codexcrm.platform.metadata.MetadataDtos;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidationEngineTest {
    private final ValidationEngine validationEngine = new ValidationEngine();

    @Test
    void rejectsUnknownFields() {
        MetadataDtos.ObjectDefinition definition = leadDefinition();

        assertThatThrownBy(() -> validationEngine.validate(definition, Map.of(
                "company", "Acme",
                "unexpected", "value"
        ))).isInstanceOf(BusinessException.class)
                .hasMessageContaining("unexpected");
    }

    @Test
    void rejectsInvalidPicklistValue() {
        MetadataDtos.ObjectDefinition definition = leadDefinition();

        assertThatThrownBy(() -> validationEngine.validate(definition, Map.of(
                "company", "Acme",
                "status", "Unknown"
        ))).isInstanceOf(BusinessException.class)
                .hasMessageContaining("status");
    }

    private MetadataDtos.ObjectDefinition leadDefinition() {
        return new MetadataDtos.ObjectDefinition(
                UUID.randomUUID(),
                "Lead",
                "Lead",
                null,
                1,
                List.of(
                        new MetadataDtos.FieldDefinition(UUID.randomUUID(), "company", "Company", FieldType.TEXT, true, true, false, 120, List.of()),
                        new MetadataDtos.FieldDefinition(UUID.randomUUID(), "status", "Status", FieldType.PICKLIST, false, false, false, 40, List.of("New", "Qualified"))
                ),
                List.of());
    }
}
