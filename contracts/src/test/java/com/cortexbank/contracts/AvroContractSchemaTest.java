package com.cortexbank.contracts;

import org.apache.avro.Schema;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class AvroContractSchemaTest {

    private static final String EVENT_NAMESPACE = "com.cortexbank.contracts.events";
    private static final List<String> ENVELOPE_FIELDS =
            List.of("eventId", "eventType", "eventVersion", "occurredAt", "correlationId", "producer", "data");

    @Test
    void everySchemaUsesSharedNamespaceAndEnvelopeAndExactMoneyRepresentation() throws IOException {
        List<Path> schemaFiles;
        try (Stream<Path> files = Files.list(Path.of("events"))) {
            schemaFiles = files.filter(path -> path.getFileName().toString().endsWith(".avsc"))
                    .sorted()
                    .toList();
        }

        assertThat(schemaFiles).hasSize(10);

        for (Path schemaFile : schemaFiles) {
            Schema eventSchema = new Schema.Parser().parse(schemaFile.toFile());
            assertThat(eventSchema.getType()).isEqualTo(Schema.Type.RECORD);
            assertThat(eventSchema.getNamespace()).isEqualTo(EVENT_NAMESPACE);
            assertThat(eventSchema.getField("eventType").defaultVal().toString())
                    .isEqualTo(eventSchema.getName());

            for (String envelopeField : ENVELOPE_FIELDS) {
                assertThat(eventSchema.getField(envelopeField))
                        .as("%s must contain envelope field %s", schemaFile, envelopeField)
                        .isNotNull();
            }

            Schema dataSchema = eventSchema.getField("data").schema();
            assertThat(dataSchema.getType()).isEqualTo(Schema.Type.RECORD);
            for (Schema.Field dataField : dataSchema.getFields()) {
                if (dataField.name().equals("amount") || dataField.name().equals("capturedAmount")) {
                    assertThat(dataField.schema().getType())
                            .as("%s.%s must preserve decimal precision", schemaFile, dataField.name())
                            .isEqualTo(Schema.Type.STRING);
                    assertThat(dataSchema.getField("currency"))
                            .as("%s money values must include their currency", schemaFile)
                            .isNotNull();
                }
            }
        }
    }
}
