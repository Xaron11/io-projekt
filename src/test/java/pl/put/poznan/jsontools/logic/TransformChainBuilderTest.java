package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.put.poznan.jsontools.JsonFixtures.json;

import ch.qos.logback.classic.Level;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.put.poznan.jsontools.LogCapture;

public class TransformChainBuilderTest {

    private final List<String> log = new ArrayList<>();
    private final JsonDocument document = new JsonDocument(json("{}"), OutputFormat.COMPACT);

    private TransformChainBuilder builderWith(TransformType... types) {
        final Map<TransformType, TransformFactory> registry = new LinkedHashMap<>();
        for (TransformType type : types) {
            registry.put(type, (inner, options) -> new RecordingDecorator(inner, type.getName(), log));
        }
        return new TransformChainBuilder(registry);
    }

    @Test
    void noOptionsReturnsDocumentUnchanged() {
        TransformChainBuilder testCase = builderWith(TransformType.values());
        TransformOptions options = TransformOptions.none();

        JsonDocument result = testCase.build(options).apply(document);

        assertThat(result).isSameAs(document);
        assertThat(log).isEmpty();
    }

    @Test
    void appliesTransformsInTransformTypeOrder() {
        TransformChainBuilder testCase = builderWith(TransformType.PRETTY, TransformType.MINIFY, TransformType.KEEP);
        TransformOptions options = TransformOptions.none().withFormat("pretty").withKeep(new String[] {"id"});

        testCase.build(options).apply(document);

        assertThat(log).containsExactly("keep", "pretty");
    }

    @Test
    void unregisteredTransformsAreReportedInAlphabeticalOrder() {
        TransformChainBuilder testCase = builderWith(TransformType.KEEP);
        TransformOptions options = TransformOptions.none().withFormat("pretty").withRemove(new String[] {"id"});

        assertThatThrownBy(() -> testCase.build(options))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Transforms not registered: pretty, remove");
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
        Map<TransformType, TransformFactory> registry = new LinkedHashMap<>();
        registry.put(TransformType.MINIFY, (inner, options) -> new RecordingDecorator(inner, "minify", log));
        TransformChainBuilder testCase = new TransformChainBuilder(registry);
        registry.put(TransformType.PRETTY, (inner, options) -> new RecordingDecorator(inner, "pretty", log));
        TransformOptions options = TransformOptions.none().withFormat("pretty");

        assertThatThrownBy(() -> testCase.build(options))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Transforms not registered: pretty");
    }

    @Test
    void defaultTransformsSupportsMinifyAndSetsCompactFormat() {
        TransformChainBuilder builder = TransformChainBuilder.withDefaultTransforms();
        TransformOptions options = TransformOptions.none().withFormat("minify");
        JsonDocument prettyDocument = new JsonDocument(json("{}"), OutputFormat.PRETTY);

        JsonDocument result = builder.build(options).apply(prettyDocument);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
    }

    @Test
    void defaultTransformsSupportsPrettyAndSetsPrettyFormat() {
        TransformChainBuilder builder = TransformChainBuilder.withDefaultTransforms();
        TransformOptions options = TransformOptions.none().withFormat("pretty");
        JsonDocument compactDocument = new JsonDocument(json("{}"), OutputFormat.COMPACT);

        JsonDocument result = builder.build(options).apply(compactDocument);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.PRETTY);
    }

    @Test
    void logsEachAddedTransformAtDebug() {
        TransformOptions options =
                TransformOptions.none().withKeep(new String[] {"a"}).withFormat("pretty");

        try (LogCapture logs = LogCapture.of(TransformChainBuilder.class)) {
            TransformChainBuilder.withDefaultTransforms().build(options);

            assertThat(logs.messages(Level.DEBUG))
                    .containsExactly("Adding transform: keep", "Adding transform: pretty");
        }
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
