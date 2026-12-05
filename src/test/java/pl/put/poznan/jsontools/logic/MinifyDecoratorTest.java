package pl.put.poznan.jsontools.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class MinifyDecoratorTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final JsonDocumentSerializer serializer = new JsonDocumentSerializer();

    @Test
    void setsOutputFormatToCompactAndProducesSingleLineJson() throws Exception {
        String prettyJson = "{\n"
                + "  \"user\": {\n"
                + "    \"fullName\": \"Jan Kowalski\",\n"
                + "    \"age\": 22\n"
                + "  },\n"
                + "  \"tags\": [\"java\", \"spring boot\"]\n"
                + "}";
        JsonNode root = mapper.readTree(prettyJson);
        JsonDocument input = new JsonDocument(root, OutputFormat.PRETTY);
        JsonTransform decorator = new MinifyDecorator(new IdentityTransform());

        JsonDocument result = decorator.apply(input);
        String serialized = serializer.serialize(result);

        assertEquals(OutputFormat.COMPACT, result.getFormat());
        assertEquals(
                "{\"user\":{\"fullName\":\"Jan Kowalski\",\"age\":22},\"tags\":[\"java\",\"spring boot\"]}",
                serialized);
        assertFalse(serialized.contains("\n"));
        assertEquals(root, mapper.readTree(serialized));
    }

    @Test
    void runsWrappedTransformBeforeMinifying() throws Exception {
        JsonNode root = mapper.readTree("{\"a\":1}");
        JsonDocument input = new JsonDocument(root, OutputFormat.COMPACT);
        JsonTransform switchToPretty = doc -> doc.withFormat(OutputFormat.PRETTY);
        JsonTransform decorator = new MinifyDecorator(switchToPretty);

        JsonDocument result = decorator.apply(input);

        assertEquals(OutputFormat.COMPACT, result.getFormat());
    }

    @Test
    void throwsExceptionWhenInnerTransformIsNull() {
        assertThrows(NullPointerException.class, () -> new MinifyDecorator(null));
    }
}
