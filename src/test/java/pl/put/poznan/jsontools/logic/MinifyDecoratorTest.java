package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.put.poznan.jsontools.JsonFixtures.json;
import static pl.put.poznan.jsontools.JsonFixtures.jsonString;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

public class MinifyDecoratorTest {

    private final JsonDocumentSerializer serializer = new JsonDocumentSerializer();

    @Test
    void setsOutputFormatToCompactAndProducesSingleLineJson() {
        JsonNode root = json("{'user':{'fullName':'Jane Smith','age':22},'tags':['java','spring boot']}");
        JsonDocument input = new JsonDocument(root, OutputFormat.PRETTY);
        JsonTransform decorator = new MinifyDecorator(new IdentityTransform());

        JsonDocument result = decorator.apply(input);
        String serialized = serializer.serialize(result);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
        assertThat(serialized)
                .isEqualTo(jsonString("{'user':{'fullName':'Jane Smith','age':22},'tags':['java','spring boot']}"))
                .doesNotContain("\n");
        assertThat(json(serialized)).isEqualTo(root);
    }

    @Test
    void runsWrappedTransformBeforeEnforcingCompactFormat() {
        JsonDocument input = new JsonDocument(json("{'a':1,'b':[1,2]}"), OutputFormat.COMPACT);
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
        assertThat(serialized).isEqualTo(jsonString("{'a':1,'b':[1,2]}"));
    }

    @Test
    void minifiesTopLevelJsonArrayAndPreservesWhitespaceInsideStrings() {
        JsonNode root = json("['  padded edges  ','text with\\nnewline']");
        JsonDocument input = new JsonDocument(root, OutputFormat.PRETTY);
        JsonTransform decorator = new MinifyDecorator(new IdentityTransform());

        JsonDocument result = decorator.apply(input);
        String serialized = serializer.serialize(result);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
        assertThat(serialized).isEqualTo(jsonString("['  padded edges  ','text with\\nnewline']"));
        assertThat(json(serialized)).isEqualTo(root);
    }

    @Test
    void throwsExceptionWhenInnerTransformIsNull() {
        assertThatThrownBy(() -> new MinifyDecorator(null)).isInstanceOf(NullPointerException.class);
    }
}
