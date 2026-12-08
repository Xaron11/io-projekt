package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.put.poznan.jsontools.JsonFixtures.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

public class TransformChainBuilderTest {

    private final List<String> log = new ArrayList<>();
    private final JsonDocument document = new JsonDocument(json("{}"), OutputFormat.COMPACT);

    private TransformChainBuilder builderWith(String... names) {
        final LinkedHashMap<String, TransformFactory> registry = new LinkedHashMap<>();
        for (String name : names) {
            registry.put(name, (inner, options) -> new RecordingDecorator(inner, name, log));
        }
        return new TransformChainBuilder(registry);
    }

    @Test
    void noOptionsReturnsDocumentUnchanged() {
        TransformChainBuilder testCase = builderWith("a", "b", "c");
        TransformOptions options = TransformOptions.none();

        JsonDocument result = testCase.build(options).apply(document);

        assertThat(result).isSameAs(document);
        assertThat(log).isEmpty();
    }

    @Test
    void appliesTransformsInRegistryOrder() {
        TransformChainBuilder testCase = builderWith("a", "b", "c");
        TransformOptions options = TransformOptions.none().withTransform("c").withTransform("a");

        testCase.build(options).apply(document);

        assertThat(log).containsExactly("a", "c");
    }

    @Test
    void unregisteredTransformsAreReportedInAlphabeticalOrder() {
        TransformChainBuilder testCase = builderWith("a");
        TransformOptions options = TransformOptions.none().withTransform("xyz").withTransform("abc");

        assertThatThrownBy(() -> testCase.build(options))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Transforms not registered: abc, xyz");
    }

    @Test
    void minifyAndPrettyCannotBeUsedTogether() {
        TransformChainBuilder testCase = builderWith(TransformChainBuilder.MINIFY, TransformChainBuilder.PRETTY);
        TransformOptions options = TransformOptions.none()
                .withTransform(TransformChainBuilder.MINIFY)
                .withTransform(TransformChainBuilder.PRETTY);

        assertThatThrownBy(() -> testCase.build(options))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Transforms minify and pretty cannot be used together");
    }

    @Test
    void keepAndRemoveCannotBeUsedTogether() {
        TransformChainBuilder testCase = builderWith(TransformChainBuilder.KEEP, TransformChainBuilder.REMOVE);
        TransformOptions options =
                TransformOptions.none().withKeep(new String[] {"id"}).withRemove(new String[] {"name"});

        assertThatThrownBy(() -> testCase.build(options))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Transforms keep and remove cannot be used together");
    }

    @Test
    void defaultTransformsRemoveGivenProperties() {
        JsonDocument input = new JsonDocument(json("{'id':1,'name':'x'}"), OutputFormat.COMPACT);
        TransformOptions options = TransformOptions.none().withRemove(new String[] {"id"});

        JsonDocument result =
                TransformChainBuilder.withDefaultTransforms().build(options).apply(input);

        assertThat(result.getNode()).isEqualTo(json("{'name':'x'}"));
    }

    @Test
    void defaultTransformsKeepGivenProperties() {
        JsonDocument input = new JsonDocument(json("{'id':1,'name':'x'}"), OutputFormat.COMPACT);
        TransformOptions options = TransformOptions.none().withKeep(new String[] {"id"});

        JsonDocument result =
                TransformChainBuilder.withDefaultTransforms().build(options).apply(input);

        assertThat(result.getNode()).isEqualTo(json("{'id':1}"));
    }

    @Test
    void registryIsCopied() {
        Map<String, TransformFactory> registry = new LinkedHashMap<>();
        registry.put("a", (inner, options) -> new RecordingDecorator(inner, "a", log));
        TransformChainBuilder testCase = new TransformChainBuilder(registry);
        registry.put("b", (inner, options) -> new RecordingDecorator(inner, "b", log));
        TransformOptions options = TransformOptions.none().withTransform("b");

        assertThatThrownBy(() -> testCase.build(options))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Transforms not registered: b");
    }

    @Test
    void defaultTransformsSupportsMinifyAndSetsCompactFormat() {
        TransformChainBuilder builder = TransformChainBuilder.withDefaultTransforms();
        TransformOptions options = TransformOptions.none().withTransform(TransformChainBuilder.MINIFY);
        JsonDocument prettyDocument = new JsonDocument(json("{}"), OutputFormat.PRETTY);

        JsonDocument result = builder.build(options).apply(prettyDocument);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
    }

    @Test
    void defaultTransformsSupportsPrettyAndSetsPrettyFormat() {
        TransformChainBuilder builder = TransformChainBuilder.withDefaultTransforms();
        TransformOptions options = TransformOptions.none().withTransform(TransformChainBuilder.PRETTY);
        JsonDocument compactDocument = new JsonDocument(json("{}"), OutputFormat.COMPACT);

        JsonDocument result = builder.build(options).apply(compactDocument);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.PRETTY);
    }

    static class RecordingDecorator extends JsonTransformDecorator {
        private final String name;
        private final List<String> log;

        RecordingDecorator(JsonTransform inner, String name, List<String> log) {
            super(inner);
            this.name = name;
            this.log = log;
        }

        @Override
        protected JsonDocument decorate(JsonDocument document) {
            log.add(name);
            return document;
        }
    }
}
