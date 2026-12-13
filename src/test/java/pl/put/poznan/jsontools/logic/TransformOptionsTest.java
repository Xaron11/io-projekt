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
        assertThat(options.getArguments(TransformType.KEEP)).isEmpty();
        assertThat(options.getArguments(TransformType.REMOVE)).isEmpty();
    }

    @Test
    void enablesOnlyRequestedTransforms() {
        TransformOptions options =
                TransformOptions.none().withKeep(new String[] {"id"}).withFormat("pretty");

        assertThat(options.getTransforms()).containsExactlyInAnyOrder(TransformType.KEEP, TransformType.PRETTY);
    }

    @Test
    void doesNotChangeOriginal() {
        TransformOptions original = TransformOptions.none();

        original.withKeep(new String[] {"id"}).withFormat("minify");

        assertThat(original.getTransforms()).isEmpty();
        assertThat(original.getArguments(TransformType.KEEP)).isEmpty();
    }

    @Test
    void keepAndRemoveCannotBeUsedTogether() {
        TransformOptions withKeep = TransformOptions.none().withKeep(new String[] {"id"});
        TransformOptions withRemove = TransformOptions.none().withRemove(new String[] {"id"});

        assertThatThrownBy(() -> withKeep.withRemove(new String[] {"name"}))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Transforms keep and remove cannot be used together");
        assertThatThrownBy(() -> withRemove.withKeep(new String[] {"name"}))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Transforms keep and remove cannot be used together");
    }

    @Test
    void minifyAndPrettyCannotBeUsedTogether() {
        TransformOptions withMinify = TransformOptions.none().withFormat("minify");
        TransformOptions withPretty = TransformOptions.none().withFormat("pretty");

        assertThatThrownBy(() -> withMinify.withFormat("pretty"))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Transforms minify and pretty cannot be used together");
        assertThatThrownBy(() -> withPretty.withFormat("minify"))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Transforms minify and pretty cannot be used together");
    }

    @Test
    void sameFormatTwiceIsAllowed() {
        TransformOptions options = TransformOptions.none().withFormat("minify").withFormat("minify");

        assertThat(options.getTransforms()).containsExactly(TransformType.MINIFY);
    }

    @Test
    void reportsMissingPropertiesBeforeConflict() {
        TransformOptions withKeep = TransformOptions.none().withKeep(new String[] {"id"});

        assertThatThrownBy(() -> withKeep.withRemove(new String[] {""}))
                .isInstanceOf(InvalidTransformOptionsException.class)
                .hasMessage("Parameter remove requires at least one property");
    }

    @Test
    void withKeepNullLeavesKeepDisabled() {
        TransformOptions options = TransformOptions.none().withKeep(null);

        assertThat(options.isEnabled(TransformType.KEEP)).isFalse();
        assertThat(options.getArguments(TransformType.KEEP)).isEmpty();
    }

    @Test
    void withKeepEnablesKeep() {
        TransformOptions options = TransformOptions.none().withKeep(new String[] {"id"});

        assertThat(options.isEnabled(TransformType.KEEP)).isTrue();
        assertThat(options.getArguments(TransformType.KEEP)).containsExactly("id");
    }

    @Test
    void withKeepKeepsOtherTransforms() {
        TransformOptions options = TransformOptions.none().withFormat("minify").withKeep(new String[] {"id"});

        assertThat(options.getTransforms()).containsExactlyInAnyOrder(TransformType.MINIFY, TransformType.KEEP);
    }

    @Test
    void trimsKeepPropertiesAndDropsBlanksAndDuplicates() {
        String[] keep = {" id", "", " ", "name ", "id"};

        TransformOptions options = TransformOptions.none().withKeep(keep);

        assertThat(options.getArguments(TransformType.KEEP)).containsExactlyInAnyOrder("id", "name");
    }

    @Test
    void keepsCaseOfKeepProperties() {
        TransformOptions options = TransformOptions.none().withKeep(new String[] {"Name", "name"});

        assertThat(options.getArguments(TransformType.KEEP)).containsExactlyInAnyOrder("Name", "name");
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

        assertThat(options.isEnabled(TransformType.REMOVE)).isFalse();
        assertThat(options.getArguments(TransformType.REMOVE)).isEmpty();
    }

    @Test
    void withRemoveEnablesRemove() {
        TransformOptions options = TransformOptions.none().withRemove(new String[] {"id"});

        assertThat(options.isEnabled(TransformType.REMOVE)).isTrue();
        assertThat(options.getArguments(TransformType.REMOVE)).containsExactly("id");
    }

    @Test
    void withRemoveKeepsOtherOptions() {
        TransformOptions options = TransformOptions.none().withFormat("minify").withRemove(new String[] {"name"});

        assertThat(options.getTransforms()).containsExactlyInAnyOrder(TransformType.MINIFY, TransformType.REMOVE);
        assertThat(options.getArguments(TransformType.REMOVE)).containsExactly("name");
    }

    @Test
    void trimsRemovePropertiesAndDropsBlanksAndDuplicates() {
        String[] remove = {" id", "", " ", "name ", "id"};

        TransformOptions options = TransformOptions.none().withRemove(remove);

        assertThat(options.getArguments(TransformType.REMOVE)).containsExactlyInAnyOrder("id", "name");
    }

    @Test
    void keepsCaseOfRemoveProperties() {
        TransformOptions options = TransformOptions.none().withRemove(new String[] {"Name", "name"});

        assertThat(options.getArguments(TransformType.REMOVE)).containsExactlyInAnyOrder("Name", "name");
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

        assertThat(options.isEnabled(TransformType.MINIFY)).isFalse();
    }

    @Test
    void withFormatMinifyEnablesMinify() {
        TransformOptions options = TransformOptions.none().withFormat("minify");

        assertThat(options.isEnabled(TransformType.MINIFY)).isTrue();
    }

    @Test
    void withFormatPrettyEnablesPretty() {
        TransformOptions options = TransformOptions.none().withFormat("pretty");

        assertThat(options.isEnabled(TransformType.PRETTY)).isTrue();
        assertThat(options.isEnabled(TransformType.MINIFY)).isFalse();
    }

    @Test
    void trimsFormatValue() {
        TransformOptions options = TransformOptions.none().withFormat("  minify ");

        assertThat(options.isEnabled(TransformType.MINIFY)).isTrue();
    }

    @Test
    void withFormatKeepsOtherOptions() {
        TransformOptions options =
                TransformOptions.none().withKeep(new String[] {"id"}).withFormat("minify");

        assertThat(options.getTransforms()).containsExactlyInAnyOrder(TransformType.KEEP, TransformType.MINIFY);
        assertThat(options.getArguments(TransformType.KEEP)).containsExactly("id");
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
        TransformOptions options = TransformOptions.none().withKeep(new String[] {"id"});
        TransformOptions removeOptions = TransformOptions.none().withRemove(new String[] {"id"});

        assertThatThrownBy(() -> options.getArguments(TransformType.KEEP).add("name"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(
                        () -> removeOptions.getArguments(TransformType.REMOVE).add("name"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> options.getTransforms().add(TransformType.MINIFY))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
