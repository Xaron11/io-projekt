package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import org.junit.jupiter.api.Test;

public class TransformOptionsTest {
    @Test
    void normalizesNames() {
        String[] testCases = {" Minify", "", " ", "pretty", "minify"};
        TransformOptions options = TransformOptions.fromNames(testCases);
        assertThat(options.getTransforms()).containsExactlyInAnyOrder("minify", "pretty");
    }

    @Test
    void emptyArrayGivesNoTransforms() {
        String[] testCases = {};
        TransformOptions options = TransformOptions.fromNames(testCases);
        assertThat(options.getTransforms()).isEmpty();
    }

    @Test
    void isEnabledReportsOnlyGivenNames() {
        String[] testCases = {"minify"};
        TransformOptions options = TransformOptions.fromNames(testCases);
        assertThat(options.isEnabled("minify")).isTrue();
        assertThat(options.isEnabled("pretty")).isFalse();
    }

    @Test
    void fromNamesGivesNoKeepProperties() {
        TransformOptions options = TransformOptions.fromNames(new String[] {"keep"});

        assertThat(options.getKeepProperties()).isEmpty();
    }

    @Test
    void trimsKeepPropertiesAndDropsBlanksAndDuplicates() {
        String[] keep = {" id", "", " ", "name ", "id"};

        TransformOptions options = TransformOptions.of(new String[] {"keep"}, keep);

        assertThat(options.getKeepProperties()).containsExactlyInAnyOrder("id", "name");
    }

    @Test
    void keepsCaseOfKeepProperties() {
        TransformOptions options = TransformOptions.of(new String[] {" KEEP"}, new String[] {"Name", "name"});

        assertThat(options.isEnabled("keep")).isTrue();
        assertThat(options.getKeepProperties()).containsExactlyInAnyOrder("Name", "name");
    }

    @Test
    void keepPropertiesCannotBeModified() {
        TransformOptions options = TransformOptions.of(new String[] {"keep"}, new String[] {"id"});

        assertThatThrownBy(() -> options.getKeepProperties().add("name"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void transformsCannotBeModified() {
        TransformOptions options = TransformOptions.fromNames(new String[] {"minify"});

        assertThatThrownBy(() -> options.getTransforms().add("pretty"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
