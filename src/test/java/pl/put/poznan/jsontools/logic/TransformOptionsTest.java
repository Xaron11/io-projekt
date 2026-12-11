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
        assertThat(options.getRemoveProperties()).isEmpty();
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
    void withRemoveNullLeavesRemoveDisabled() {
        TransformOptions options = TransformOptions.none().withRemove(null);

        assertThat(options.isEnabled(TransformChainBuilder.REMOVE)).isFalse();
        assertThat(options.getRemoveProperties()).isEmpty();
    }

    @Test
    void withRemoveEnablesRemove() {
        TransformOptions options = TransformOptions.none().withRemove(new String[] {"id"});

        assertThat(options.isEnabled(TransformChainBuilder.REMOVE)).isTrue();
        assertThat(options.getRemoveProperties()).containsExactly("id");
    }

    @Test
    void withRemoveKeepsOtherOptions() {
        TransformOptions options = TransformOptions.none()
                .withTransform("a")
                .withKeep(new String[] {"id"})
                .withRemove(new String[] {"name"});

        assertThat(options.getTransforms())
                .containsExactlyInAnyOrder("a", TransformChainBuilder.KEEP, TransformChainBuilder.REMOVE);
        assertThat(options.getKeepProperties()).containsExactly("id");
        assertThat(options.getRemoveProperties()).containsExactly("name");
    }

    @Test
    void trimsRemovePropertiesAndDropsBlanksAndDuplicates() {
        String[] remove = {" id", "", " ", "name ", "id"};

        TransformOptions options = TransformOptions.none().withRemove(remove);

        assertThat(options.getRemoveProperties()).containsExactlyInAnyOrder("id", "name");
    }

    @Test
    void keepsCaseOfRemoveProperties() {
        TransformOptions options = TransformOptions.none().withRemove(new String[] {"Name", "name"});

        assertThat(options.getRemoveProperties()).containsExactlyInAnyOrder("Name", "name");
    }

    @Test
    void rejectsRemoveWithoutProperties() {
        assertThatThrownBy(() -> TransformOptions.none().withRemove(new String[] {"", " "}))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Parameter remove requires at least one property");
        assertThatThrownBy(() -> TransformOptions.none().withRemove(new String[] {}))
                .isInstanceOf(InvalidTransformOptionsException.class);
    }

    @Test
    void withFormatNullLeavesMinifyDisabled() {
        TransformOptions options = TransformOptions.none().withFormat(null);

        assertThat(options.isEnabled(TransformChainBuilder.MINIFY)).isFalse();
    }

    @Test
    void withFormatMinifyEnablesMinify() {
        TransformOptions options = TransformOptions.none().withFormat("minify");

        assertThat(options.isEnabled(TransformChainBuilder.MINIFY)).isTrue();
    }

    @Test
    void withFormatPrettyEnablesPretty() {
        TransformOptions options = TransformOptions.none().withFormat("pretty");

        assertThat(options.isEnabled(TransformChainBuilder.PRETTY)).isTrue();
        assertThat(options.isEnabled(TransformChainBuilder.MINIFY)).isFalse();
    }

    @Test
    void trimsFormatValue() {
        TransformOptions options = TransformOptions.none().withFormat("  minify ");

        assertThat(options.isEnabled(TransformChainBuilder.MINIFY)).isTrue();
    }

    @Test
    void withFormatKeepsOtherOptions() {
        TransformOptions options =
                TransformOptions.none().withKeep(new String[] {"id"}).withFormat("minify");

        assertThat(options.getTransforms())
                .containsExactlyInAnyOrder(TransformChainBuilder.KEEP, TransformChainBuilder.MINIFY);
        assertThat(options.getKeepProperties()).containsExactly("id");
    }

    @Test
    void rejectsUnsupportedFormat() {
        assertThatThrownBy(() -> TransformOptions.none().withFormat("abc"))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Parameter format must be one of: minify, pretty");
    }

    @Test
    void formatIsCaseSensitive() {
        assertThatThrownBy(() -> TransformOptions.none().withFormat("Minify"))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Parameter format must be one of: minify, pretty");
    }

    @Test
    void rejectsEmptyFormat() {
        assertThatThrownBy(() -> TransformOptions.none().withFormat(""))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Parameter format must be one of: minify, pretty");
    }

    @Test
    void setsCannotBeModified() {
        TransformOptions options =
                TransformOptions.none().withKeep(new String[] {"id"}).withRemove(new String[] {"id"});

        assertThatThrownBy(() -> options.getKeepProperties().add("name"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> options.getRemoveProperties().add("name"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> options.getTransforms().add("a")).isInstanceOf(UnsupportedOperationException.class);
    }
}
