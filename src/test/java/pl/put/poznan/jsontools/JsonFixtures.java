package pl.put.poznan.jsontools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

/**
 * JSON for tests, in one convention:
 *
 * <ul>
 *   <li>short JSON inline, written with single quotes: {@code json("{'a':1}")};
 *   <li>multi-line or frequently repeated JSON in {@code src/test/resources/fixtures}: {@code fixture("simple.json")}.
 * </ul>
 *
 * <p>Single quotes become double quotes, so they cannot appear inside JSON strings.
 */
public final class JsonFixtures {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonFixtures() {}

    /**
     * @param singleQuoted JSON with single quotes instead of double quotes
     * @return the same JSON with double quotes, e.g. for a request body or an expected response
     */
    public static String jsonString(String singleQuoted) {
        return singleQuoted.replace('\'', '"');
    }

    /**
     * @param singleQuoted JSON with single quotes instead of double quotes
     * @return parsed JSON tree
     */
    public static JsonNode json(String singleQuoted) {
        try {
            return MAPPER.readTree(jsonString(singleQuoted));
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid test JSON: " + singleQuoted, e);
        }
    }

    /**
     * @param name file name in {@code src/test/resources/fixtures}
     * @return parsed JSON tree
     */
    public static JsonNode fixture(String name) {
        final URL resource = JsonFixtures.class.getResource("/fixtures/" + name);
        if (resource == null) {
            throw new IllegalArgumentException("Missing fixture: " + name);
        }
        try {
            return MAPPER.readTree(resource);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read fixture: " + name, e);
        }
    }
}
