package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

public class TransformOptionsTest {
    @Test
    void noneEnablesNothing() {
        TransformOptions options = TransformOptions.none();

        assertThat(options.getTransforms()).isEmpty();
        assertThat(options.getKeepProperties()).isEmpty();
    }

    @Test
    void withTransformEnablesOnlyGivenNames() {
        TransformOptions options = TransformOptions.none().withTransform("a").withTransform("b");

        assertThat(options.isEnabled("a")).isTrue();
        assertThat(options.isEnabled("b")).isTrue();
        assertThat(options.isEnabled("c")).isFalse();
    }

    @Test
    void withTransformDoesNotChangeOriginal() {
        TransformOptions original = TransformOptions.none();

        original.withTransform("a");

        assertThat(original.isEnabled("a")).isFalse();
    }

    @Test
    void withKeepNullLeavesKeepDisabled() {
        TransformOptions options = TransformOptions.none().withKeep(null);

        assertThat(options.isEnabled(TransformChainBuilder.KEEP)).isFalse();
        assertThat(options.getKeepProperties()).isEmpty();
    }

    @Test
    void withKeepEnablesKeep() {
        TransformOptions options = TransformOptions.none().withKeep(new String[] {"id"});

        assertThat(options.isEnabled(TransformChainBuilder.KEEP)).isTrue();
        assertThat(options.getKeepProperties()).containsExactly("id");
    }

    @Test
    void withKeepKeepsOtherTransforms() {
        TransformOptions options = TransformOptions.none().withTransform("a").withKeep(new String[] {"id"});

        assertThat(options.getTransforms()).containsExactlyInAnyOrder("a", TransformChainBuilder.KEEP);
    }

    @Test
    void trimsKeepPropertiesAndDropsBlanksAndDuplicates() {
        String[] keep = {" id", "", " ", "name ", "id"};

        TransformOptions options = TransformOptions.none().withKeep(keep);

        assertThat(options.getKeepProperties()).containsExactlyInAnyOrder("id", "name");
    }

    @Test
    void keepsCaseOfKeepProperties() {
        TransformOptions options = TransformOptions.none().withKeep(new String[] {"Name", "name"});

        assertThat(options.getKeepProperties()).containsExactlyInAnyOrder("Name", "name");
    }

    @Test
    void rejectsKeepWithoutProperties() {
        assertThatThrownBy(() -> TransformOptions.none().withKeep(new String[] {"", " "}))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Parameter keep requires at least one property");
        assertThatThrownBy(() -> TransformOptions.none().withKeep(new String[] {}))
                .isInstanceOf(InvalidTransformOptionsException.class);
    }

    @Test
    void setsCannotBeModified() {
        TransformOptions options = TransformOptions.none().withKeep(new String[] {"id"});

        assertThatThrownBy(() -> options.getKeepProperties().add("name"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> options.getTransforms().add("a")).isInstanceOf(UnsupportedOperationException.class);
    }
}
