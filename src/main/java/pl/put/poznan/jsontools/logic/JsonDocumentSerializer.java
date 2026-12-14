package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Serializes a {@link JsonDocument} according to its {@link OutputFormat}.
 */
public class JsonDocumentSerializer {

    /** Logger of this serializer. */
    private static final Logger logger = LoggerFactory.getLogger(JsonDocumentSerializer.class);

    /** Jackson mapper writing the JSON tree to text. */
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Creates a serializer.
     */
    public JsonDocumentSerializer() {}

    /**
     * Writes the document as JSON text in its output format.
     *
     * @param document document to serialize
     * @return JSON string
     * @throws IllegalStateException if serialization fails (server-side error)
     */
    public String serialize(JsonDocument document) {
        final OutputFormat format = document.getFormat();
        logger.debug("Serializing document as {}", format);

        try {
            switch (format) {
                case COMPACT:
                    return objectMapper.writeValueAsString(document.getNode());
                case PRETTY:
                    return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(document.getNode());
                default:
                    throw new IllegalStateException("Unsupported output format: " + format);
            }
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize JSON document", e);
        }
    }
}
