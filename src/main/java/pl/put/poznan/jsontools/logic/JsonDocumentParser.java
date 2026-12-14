package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.put.poznan.jsontools.logic.exception.InvalidJsonException;

/**
 * Parses request bodies into {@link JsonDocument}s; the counterpart of {@link JsonDocumentSerializer}.
 */
public class JsonDocumentParser {
    /** Jackson mapper that rejects content after the first JSON document. */
    private static final ObjectMapper objectMapper =
            new ObjectMapper().enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    /**
     * Creates a parser.
     */
    public JsonDocumentParser() {}

    /**
     * Parses JSON text into a document in compact format.
     *
     * @param json JSON text
     * @return document with the parsed tree and {@link OutputFormat#COMPACT} format
     * @throws JsonProcessingException if the text is not a single valid JSON document
     * @throws InvalidJsonException if the text contains no JSON document (e.g. whitespace only)
     */
    public JsonDocument parse(String json) throws JsonProcessingException {
        return new JsonDocument(parseNode(json), OutputFormat.COMPACT);
    }

    /**
     * Parses JSON text into a JSON tree.
     *
     * @param json JSON text
     * @return root of the parsed tree
     * @throws JsonProcessingException if the text is not a single valid JSON document
     * @throws InvalidJsonException if the text contains no JSON document (e.g. whitespace only)
     */
    public JsonNode parseNode(String json) throws JsonProcessingException {
        final JsonNode node = objectMapper.readTree(json);
        if (node.isMissingNode()) {
            throw new InvalidJsonException("Request body is empty");
        }
        return node;
    }
}
