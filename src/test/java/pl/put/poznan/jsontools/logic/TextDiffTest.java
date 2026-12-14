package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.put.poznan.jsontools.JsonFixtures.fixtureText;
import static pl.put.poznan.jsontools.JsonFixtures.jsonString;

import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.Test;
import pl.put.poznan.jsontools.LogCapture;

class TextDiffTest {

    @Test
    void findsNoDifferencesInIdenticalTexts() {
        String text = fixtureText("diff-left.json");

        assertThat(TextDiff.differingLines(text, text)).isEmpty();
    }

    @Test
    void returnsNumbersOfDifferingLines() {
        assertThat(TextDiff.differingLines(fixtureText("diff-left.json"), fixtureText("diff-right.json")))
                .containsExactly(2, 4);
    }

    @Test
    void findsNoDifferencesInTwoEmptyTexts() {
        assertThat(TextDiff.differingLines("", "")).isEmpty();
    }

    @Test
    void marksWholeTextAsDifferentWhenLeftIsEmpty() {
        assertThat(TextDiff.differingLines("", "a\nb\nc")).containsExactly(1, 2, 3);
    }

    @Test
    void marksWholeTextAsDifferentWhenRightIsEmpty() {
        assertThat(TextDiff.differingLines("a\nb", "")).containsExactly(1, 2);
    }

    @Test
    void marksExtraLinesOfLongerTextAsDifferent() {
        assertThat(TextDiff.differingLines("a\nb", "a\nb\nc\nd")).containsExactly(3, 4);
    }

    @Test
    void comparesLinesByPosition() {
        assertThat(TextDiff.differingLines("a\nb\nc", "x\na\nb\nc")).containsExactly(1, 2, 3, 4);
    }

    @Test
    void treatsCrLfAsLineSeparator() {
        assertThat(TextDiff.differingLines("a\r\nb", "a\nb")).isEmpty();
    }

    @Test
    void ignoresSingleTrailingNewline() {
        assertThat(TextDiff.differingLines("a\nb\n", "a\nb")).isEmpty();
    }

    @Test
    void countsEmptyLinesInsideText() {
        assertThat(TextDiff.differingLines("a\n\nb", "a\nx\nb")).containsExactly(2);
    }

    @Test
    void treatsWhitespaceAsSignificant() {
        assertThat(TextDiff.differingLines(jsonString("'a': 1"), jsonString("'a':1")))
                .containsExactly(1);
    }

    @Test
    void rejectsNullText() {
        assertThatThrownBy(() -> TextDiff.differingLines(null, "a")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> TextDiff.differingLines("a", null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void logsLineCountsAtDebug() {
        try (LogCapture logs = LogCapture.of(TextDiff.class)) {
            TextDiff.differingLines("a\nb", "a");

            assertThat(logs.messages(Level.DEBUG)).containsExactly("Comparing 2 and 1 lines");
        }
    }
}
