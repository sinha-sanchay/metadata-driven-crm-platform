package com.codexcrm.platform.metadata;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MetadataMapperTest {
    @Test
    void roundTripsEnumValues() {
        MetadataMapper mapper = new MetadataMapper(new ObjectMapper());
        MetadataFieldEntity field = mapper.toField(new MetadataDtos.FieldRequest(
                "stage",
                "Stage",
                FieldType.PICKLIST,
                true,
                false,
                false,
                50,
                List.of("Prospecting", "Closed Won")
        ));

        MetadataDtos.FieldDefinition definition = mapper.toDefinition(field);

        assertThat(definition.enumValues()).containsExactly("Prospecting", "Closed Won");
    }
}
