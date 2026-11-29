package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class JsonDocumentSerializerTest {
    private final JsonDocumentSerializer documentSerializer = new JsonDocumentSerializer();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private JsonNode rootJsonNode;

    @BeforeEach
    void loadFixtures() throws IOException {
        rootJsonNode = objectMapper.readTree(getClass().getResource("/fixtures/simple.json"));
    }

    @Test
    void compactProducesJsonWithoutWhitespace() {
        JsonDocument document = new JsonDocument(rootJsonNode, OutputFormat.COMPACT);

        String testCase = documentSerializer.serialize(document);
        assertThat(testCase).isEqualTo("{\"a\":1,\"b\":[1,2]}");
    }

    @Test
    void prettyProducesMultilineJson() {
        JsonDocument document = new JsonDocument(rootJsonNode, OutputFormat.PRETTY);

        String testCase = documentSerializer.serialize(document);
        assertThat(testCase).contains("\n");
    }

    @Test
    void prettyKeepsTheSameContent() throws IOException {
        JsonDocument document = new JsonDocument(rootJsonNode, OutputFormat.PRETTY);

        String testCase = documentSerializer.serialize(document);
        JsonNode testJsonNode = objectMapper.readTree(testCase);
        assertThat(testJsonNode).isEqualTo(rootJsonNode);
    }
}
