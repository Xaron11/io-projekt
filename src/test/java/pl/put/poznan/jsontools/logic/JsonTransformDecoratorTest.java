package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.put.poznan.jsontools.JsonFixtures.json;

import ch.qos.logback.classic.Level;
import java.util.Set;
import org.junit.jupiter.api.Test;
import pl.put.poznan.jsontools.LogCapture;

class JsonTransformDecoratorTest {

    @Test
    void logsEveryAppliedDecoratorFromTheInsideOut() {
        JsonTransform chain = new PrettyDecorator(new KeepPropertiesDecorator(new IdentityTransform(), Set.of("a")));

        try (LogCapture logs = LogCapture.of(JsonTransformDecorator.class)) {
            chain.apply(new JsonDocument(json("{'a':1,'b':2}"), OutputFormat.COMPACT));

            assertThat(logs.messages(Level.DEBUG))
                    .containsExactly("Applying KeepPropertiesDecorator", "Applying PrettyDecorator");
        }
    }
}
