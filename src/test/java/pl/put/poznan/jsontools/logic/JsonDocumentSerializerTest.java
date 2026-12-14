package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.put.poznan.jsontools.JsonFixtures.fixture;
import static pl.put.poznan.jsontools.JsonFixtures.json;
import static pl.put.poznan.jsontools.JsonFixtures.jsonString;

import ch.qos.logback.classic.Level;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import pl.put.poznan.jsontools.LogCapture;

public class JsonDocumentSerializerTest {
    private final JsonDocumentSerializer documentSerializer = new JsonDocumentSerializer();
    private final JsonNode rootJsonNode = fixture("simple.json");

    @Test
    void compactProducesJsonWithoutWhitespace() {
        JsonDocument document = new JsonDocument(rootJsonNode, OutputFormat.COMPACT);

        String testCase = documentSerializer.serialize(document);
        assertThat(testCase).isEqualTo(jsonString("{'a':1,'b':[1,2]}"));
    }

    @Test
    void prettyProducesMultilineJson() {
        JsonDocument document = new JsonDocument(rootJsonNode, OutputFormat.PRETTY);

        String testCase = documentSerializer.serialize(document);
        assertThat(testCase).contains("\n");
    }

    @Test
    void prettyKeepsTheSameContent() {
        JsonDocument document = new JsonDocument(rootJsonNode, OutputFormat.PRETTY);

        String testCase = documentSerializer.serialize(document);
        assertThat(json(testCase)).isEqualTo(rootJsonNode);
    }

    @Test
    void logsFormatAtDebug() {
        try (LogCapture logs = LogCapture.of(JsonDocumentSerializer.class)) {
            documentSerializer.serialize(new JsonDocument(rootJsonNode, OutputFormat.PRETTY));

            assertThat(logs.messages(Level.DEBUG)).containsExactly("Serializing document as PRETTY");
        }
    }
}
