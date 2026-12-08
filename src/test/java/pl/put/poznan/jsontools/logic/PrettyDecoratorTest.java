package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.put.poznan.jsontools.JsonFixtures.json;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

public class PrettyDecoratorTest {

    private final JsonDocumentSerializer serializer = new JsonDocumentSerializer();

    @Test
    void setsOutputFormatToPrettyAndIndentsNestedValues() {
        JsonNode root = json("{'user':{'fullName':'Jane Smith','age':22},'tags':['java','spring boot']}");
        JsonDocument input = new JsonDocument(root, OutputFormat.COMPACT);
        JsonTransform decorator = new PrettyDecorator(new IdentityTransform());

        JsonDocument result = decorator.apply(input);
        String serialized = serializer.serialize(result);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.PRETTY);
        assertThat(serialized).contains("\n");
        assertThat(indentOf(serialized, "fullName")).isGreaterThan(indentOf(serialized, "user"));
        assertThat(json(serialized)).isEqualTo(root);
    }

    @Test
    void runsWrappedTransformBeforeEnforcingPrettyFormat() {
        JsonDocument input = new JsonDocument(json("{'a':1,'b':[1,2]}"), OutputFormat.PRETTY);
        AtomicBoolean wrappedExecuted = new AtomicBoolean(false);
        JsonTransform switchToCompact = doc -> {
            wrappedExecuted.set(true);
            return doc.withFormat(OutputFormat.COMPACT);
        };
        JsonTransform decorator = new PrettyDecorator(switchToCompact);

        JsonDocument result = decorator.apply(input);

        assertThat(wrappedExecuted).isTrue();
        assertThat(result.getFormat()).isEqualTo(OutputFormat.PRETTY);
        assertThat(serializer.serialize(result)).contains("\n");
    }

    @Test
    void keepsDataShapeAndWhitespaceInsideStrings() {
        JsonNode root = json("['  padded edges  ','single line']");
        JsonDocument input = new JsonDocument(root, OutputFormat.COMPACT);
        JsonTransform decorator = new PrettyDecorator(new IdentityTransform());

        JsonDocument result = decorator.apply(input);

        assertThat(result.getNode()).isSameAs(root);
        assertThat(json(serializer.serialize(result))).isEqualTo(root);
    }

    @Test
    void throwsExceptionWhenInnerTransformIsNull() {
        assertThatThrownBy(() -> new PrettyDecorator(null)).isInstanceOf(NullPointerException.class);
    }

    private static int indentOf(String serialized, String property) {
        return serialized
                .lines()
                .filter(line -> line.contains('"' + property + '"'))
                .findFirst()
                .map(line -> line.length() - line.stripLeading().length())
                .orElseThrow(() -> new AssertionError("Property not found in output: " + property));
    }
}
