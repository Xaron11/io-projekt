package pl.put.poznan.jsontools.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.put.poznan.jsontools.JsonFixtures.jsonString;

import ch.qos.logback.classic.Level;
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
class JsonToolsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Sends a request whose body is JSON written with single quotes. */
    private ResultActions postJson(String url, String singleQuotedBody) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(jsonString(singleQuotedBody)));
    }

    @Test
    void returnsCompactJsonWithoutOptions() throws Exception {
        postJson("/api/json", "{ 'a' : 1, 'b' : [1, 2] }")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'a':1,'b':[1,2]}")));
    }

    @Test
    void rejectsInvalidJson() throws Exception {
        postJson("/api/json", "{'a': ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", startsWith("Invalid JSON")));
    }

    @Test
    void rejectsContentAfterJsonDocument() throws Exception {
        postJson("/api/json", "{'a': 1}}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", startsWith("Invalid JSON")));
    }

    @Test
    void rejectsWhitespaceOnlyBody() throws Exception {
        postJson("/api/json", "   ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Request body is empty"));
    }

    @Test
    void ignoresUnknownParameters() throws Exception {
        postJson("/api/json?transforms=abc", "{'a': 1}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'a':1}")));
    }

    @Test
    void keepsGivenProperties() throws Exception {
        postJson("/api/json?keep=id,name", "{'id':1,'name':'x','age':3}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'id':1,'name':'x'}")));
    }

    @Test
    void keepsGivenPropertiesInNestedObjectsAndArrays() throws Exception {
        postJson("/api/json?keep=users,name", "{'users':[{'name':'a','age':1},{'name':'b'}],'total':2}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'users':[{'name':'a'},{'name':'b'}]}")));
    }

    @Test
    void acceptsRepeatedKeepParameter() throws Exception {
        postJson("/api/json?keep=id&keep=name", "{'id':1,'name':'x','age':3}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'id':1,'name':'x'}")));
    }

    @Test
    void keepIsCaseSensitive() throws Exception {
        postJson("/api/json?keep=Name", "{'Name':1,'name':2}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'Name':1}")));
    }

    @Test
    void rejectsEmptyKeep() throws Exception {
        postJson("/api/json?keep=", "{'a': 1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parameter keep requires at least one property"));
    }

    @Test
    void rejectsKeepWithOnlySeparators() throws Exception {
        postJson("/api/json?keep=,", "{'a': 1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parameter keep requires at least one property"));
    }

    @Test
    void removesGivenProperties() throws Exception {
        postJson("/api/json?remove=id,age", "{'id':1,'name':'x','age':3}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'name':'x'}")));
    }

    @Test
    void removesGivenPropertiesInNestedObjectsAndArrays() throws Exception {
        postJson("/api/json?remove=age", "{'users':[{'name':'a','age':1},{'name':'b'}],'age':2}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'users':[{'name':'a'},{'name':'b'}]}")));
    }

    @Test
    void acceptsRepeatedRemoveParameter() throws Exception {
        postJson("/api/json?remove=id&remove=age", "{'id':1,'name':'x','age':3}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'name':'x'}")));
    }

    @Test
    void removeIsCaseSensitive() throws Exception {
        postJson("/api/json?remove=Name", "{'Name':1,'name':2}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'name':2}")));
    }

    @Test
    void rejectsEmptyRemove() throws Exception {
        postJson("/api/json?remove=", "{'a': 1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parameter remove requires at least one property"));
    }

    @Test
    void rejectsRemoveWithOnlySeparators() throws Exception {
        postJson("/api/json?remove=,", "{'a': 1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parameter remove requires at least one property"));
    }

    @Test
    void rejectsKeepAndRemoveTogether() throws Exception {
        postJson("/api/json?keep=a&remove=b", "{'a': 1, 'b': 2}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Transforms keep and remove cannot be used together"));
    }

    @Test
    void rejectsInvalidJsonWithRemove() throws Exception {
        postJson("/api/json?remove=a", "{'a': ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", startsWith("Invalid JSON")));
    }

    @Test
    void minifiesWhenFormatIsMinify() throws Exception {
        postJson("/api/json?format=minify", "{ 'a' : 1, 'b' : [1, 2] }")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'a':1,'b':[1,2]}")));
    }

    @Test
    void combinesKeepWithMinify() throws Exception {
        postJson("/api/json?keep=id&format=minify", "{'id':1,'name':'x','age':3}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'id':1}")));
    }

    @Test
    void combinesRemoveWithMinify() throws Exception {
        postJson("/api/json?remove=id&format=minify", "{'id':1,'name':'x'}")
                .andExpect(status().isOk())
                .andExpect(content().string(jsonString("{'name':'x'}")));
    }

    @Test
    void rejectsUnsupportedFormat() throws Exception {
        postJson("/api/json?format=abc", "{'a': 1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parameter format must be one of: minify, pretty"));
    }

    @Test
    void prettyPrintsWhenFormatIsPretty() throws Exception {
        postJson("/api/json?format=pretty", "{'a':1,'b':[1,2]}")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\n")))
                .andExpect(jsonPath("$.a").value(1))
                .andExpect(jsonPath("$.b").isArray());
    }

    @Test
    void combinesKeepWithPretty() throws Exception {
        postJson("/api/json?keep=id&format=pretty", "{'id':1,'name':'x'}")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\n")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").doesNotExist());
    }

    @Test
    void rejectsEmptyFormat() throws Exception {
        postJson("/api/json?format=", "{'a': 1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parameter format must be one of: minify, pretty"));
    }

    @Test
    void logsRequestParametersAndResultAtInfo() throws Exception {
        try (LogCapture logs = LogCapture.of(JsonToolsController.class)) {
            postJson("/api/json?keep=id", "{'id':1,'name':'x'}").andExpect(status().isOk());

            assertThat(logs.messages(Level.INFO))
                    .containsExactly(
                            "Transform request: keep=[id], remove=null, format=null",
                            "Transform completed, 1 transform(s) applied");
        }
    }

    @Test
    void logsRejectedRequestAtWarn() throws Exception {
        try (LogCapture logs = LogCapture.of(ApiExceptionHandler.class)) {
            postJson("/api/json?keep=a&remove=b", "{'a':1}").andExpect(status().isBadRequest());

            assertThat(logs.messages(Level.WARN))
                    .containsExactly("Rejected POST /api/json: Transforms keep and remove cannot be used together");
        }
    }

    @Test
    void logsInvalidJsonAtWarn() throws Exception {
        try (LogCapture logs = LogCapture.of(ApiExceptionHandler.class)) {
            postJson("/api/json", "{'a': ").andExpect(status().isBadRequest());

            assertThat(logs.messages(Level.WARN))
                    .hasSize(1)
                    .allMatch(message -> message.startsWith("Rejected POST /api/json: Invalid JSON"));
        }
    }
}
