package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

public class MinifyDecoratorTest {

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

        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
        assertThat(serialized)
                .isEqualTo("{\"user\":{\"fullName\":\"Jan Kowalski\",\"age\":22},\"tags\":[\"java\",\"spring boot\"]}")
                .doesNotContain("\n");
        assertThat(mapper.readTree(serialized)).isEqualTo(root);
    }

    @Test
    void runsWrappedTransformBeforeEnforcingCompactFormat() throws Exception {
        JsonNode root = mapper.readTree("{\n  \"a\": 1,\n  \"b\": [1, 2]\n}");
        JsonDocument input = new JsonDocument(root, OutputFormat.COMPACT);
        AtomicBoolean wrappedExecuted = new AtomicBoolean(false);
        JsonTransform switchToPretty = doc -> {
            wrappedExecuted.set(true);
            return doc.withFormat(OutputFormat.PRETTY);
        };
        JsonTransform decorator = new MinifyDecorator(switchToPretty);

        JsonDocument result = decorator.apply(input);
        String serialized = serializer.serialize(result);

        assertThat(wrappedExecuted).isTrue();
        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
        assertThat(serialized).isEqualTo("{\"a\":1,\"b\":[1,2]}");
    }

    @Test
    void minifiesTopLevelJsonArrayAndPreservesWhitespaceInsideStrings() throws Exception {
        String prettyArray = "[\n" + "  \"  spacje na brzegach  \",\n" + "  \"tekst z\\nnową linią\"\n" + "]";
        JsonNode root = mapper.readTree(prettyArray);
        JsonDocument input = new JsonDocument(root, OutputFormat.PRETTY);
        JsonTransform decorator = new MinifyDecorator(new IdentityTransform());

        JsonDocument result = decorator.apply(input);
        String serialized = serializer.serialize(result);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
        assertThat(serialized).isEqualTo("[\"  spacje na brzegach  \",\"tekst z\\nnową linią\"]");
        assertThat(mapper.readTree(serialized)).isEqualTo(root);
    }

    @Test
    void throwsExceptionWhenInnerTransformIsNull() {
        assertThatThrownBy(() -> new MinifyDecorator(null)).isInstanceOf(NullPointerException.class);
    }
}
