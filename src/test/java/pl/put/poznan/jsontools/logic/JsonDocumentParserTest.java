package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.put.poznan.jsontools.JsonFixtures.json;
import static pl.put.poznan.jsontools.JsonFixtures.jsonString;

import ch.qos.logback.classic.Level;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;
import pl.put.poznan.jsontools.LogCapture;
import pl.put.poznan.jsontools.logic.exception.InvalidJsonException;

public class JsonDocumentParserTest {
    private final JsonDocumentParser parser = new JsonDocumentParser();

    @Test
    void parsesJsonIntoCompactDocument() throws JsonProcessingException {
        JsonDocument result = parser.parse(jsonString("{'a':1,'b':[1,2]}"));

        assertThat(result.getNode()).isEqualTo(json("{'a':1,'b':[1,2]}"));
        assertThat(result.getFormat()).isEqualTo(OutputFormat.COMPACT);
    }

    @Test
    void parsesScalarDocument() throws JsonProcessingException {
        assertThat(parser.parse("42").getNode()).isEqualTo(json("42"));
    }

    @Test
    void rejectsEmptyText() {
        assertThatThrownBy(() -> parser.parse("  \n"))
                .isInstanceOf(InvalidJsonException.class)
                .hasMessage("Request body is empty");
    }

    @Test
    void parseNodeReturnsTree() throws JsonProcessingException {
        assertThat(parser.parseNode(jsonString("{'a':[1,2]}"))).isEqualTo(json("{'a':[1,2]}"));
    }

    @Test
    void parseNodeRejectsEmptyText() {
        assertThatThrownBy(() -> parser.parseNode(""))
                .isInstanceOf(InvalidJsonException.class)
                .hasMessage("Request body is empty");
    }

    @Test
    void rejectsInvalidJson() {
        assertThatThrownBy(() -> parser.parse("{")).isInstanceOf(JsonProcessingException.class);
    }

    @Test
    void rejectsTrailingTokens() {
        assertThatThrownBy(() -> parser.parse("{} {}")).isInstanceOf(JsonProcessingException.class);
    }

    @Test
    void logsInputAtDebug() throws JsonProcessingException {
        try (LogCapture logs = LogCapture.of(JsonDocumentParser.class)) {
            parser.parse(jsonString("{'a':1}"));

            assertThat(logs.messages(Level.DEBUG))
                    .containsExactly("Parsing request body (7 characters)", "Parsed JSON: {\"a\":1}");
        }
    }
}
