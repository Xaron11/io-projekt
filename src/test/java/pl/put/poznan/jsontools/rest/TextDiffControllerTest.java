package pl.put.poznan.jsontools.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.put.poznan.jsontools.JsonFixtures.fixtureText;
import static pl.put.poznan.jsontools.JsonFixtures.jsonString;

import ch.qos.logback.classic.Level;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pl.put.poznan.jsontools.LogCapture;
import pl.put.poznan.jsontools.app.JsonToolsApplication;

@SpringBootTest(classes = JsonToolsApplication.class)
@AutoConfigureMockMvc
class TextDiffControllerTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    private ResultActions postBody(String body) throws Exception {
        return mockMvc.perform(
                post("/api/diff").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    /** Sends the texts as {@code {"left": ..., "right": ...}}, escaped by Jackson. */
    private ResultActions postDiff(String left, String right) throws Exception {
        return postBody(mapper.writeValueAsString(Map.of("left", left, "right", right)));
    }

    @Test
    void returnsNumbersOfDifferingLines() throws Exception {
        postDiff(fixtureText("diff-left.json"), fixtureText("diff-right.json"))
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'lines':[2,4]}")));
    }

    @Test
    void returnsNoLinesForIdenticalTexts() throws Exception {
        postDiff("a", "a").andExpect(status().isOk()).andExpect(content().string(jsonString("{'lines':[]}")));
    }

    @Test
    void returnsNoLinesForTwoEmptyTexts() throws Exception {
        postDiff("", "").andExpect(status().isOk()).andExpect(content().string(jsonString("{'lines':[]}")));
    }

    @Test
    void returnsAllLinesWhenOneTextIsEmpty() throws Exception {
        postDiff("", "a\nb").andExpect(status().isOk()).andExpect(content().string(jsonString("{'lines':[1,2]}")));
    }

    @Test
    void rejectsMissingText() throws Exception {
        postBody(jsonString("{'left': 'a'}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Fields left and right must be strings"));
    }

    @Test
    void rejectsNonStringText() throws Exception {
        postBody(jsonString("{'left': 'a', 'right': 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Fields left and right must be strings"));
    }

    @Test
    void rejectsInvalidJson() throws Exception {
        postBody(jsonString("{'left': "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", startsWith("Invalid JSON")));
    }

    @Test
    void rejectsEmptyBody() throws Exception {
        postBody("   ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Request body is empty"));
    }

    @Test
    void logsRequestAndResultAtInfo() throws Exception {
        try (LogCapture logs = LogCapture.of(TextDiffController.class)) {
            postDiff("a\nb", "a\nc").andExpect(status().isOk());

            assertThat(logs.messages(Level.INFO))
                    .containsExactly("Diff request received", "Diff completed, 1 differing line(s)");
        }
    }

    @Test
    void logsRejectedRequestAtWarn() throws Exception {
        try (LogCapture logs = LogCapture.of(ApiExceptionHandler.class)) {
            postBody("{\"left\": \"a\"}").andExpect(status().isBadRequest());

            assertThat(logs.messages(Level.WARN))
                    .containsExactly("Rejected POST /api/diff: Fields left and right must be strings");
        }
    }
}
