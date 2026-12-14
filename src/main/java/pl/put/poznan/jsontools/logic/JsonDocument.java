package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Objects;
import org.springframework.lang.NonNull;

/**
 * Immutable JSON tree with its output format, passed through the chain of transforms.
 */
public class JsonDocument {
    /** Root of the JSON tree. */
    private final JsonNode node;
    /** Format used when serializing the document. */
    private final OutputFormat format;

    /**
     * Creates a document from a JSON tree and an output format.
     *
     * @param node   root of the JSON tree
     * @param format output format
     */
    public JsonDocument(@NonNull JsonNode node, @NonNull OutputFormat format) {
        this.node = Objects.requireNonNull(node, "Node must not be null");
        this.format = Objects.requireNonNull(format, "Format must not be null");
    }

    /**
     * Returns the JSON tree. It is mutable, so transforms should change a {@code deepCopy()}.
     *
     * @return root of the JSON tree
     */
    public JsonNode getNode() {
        return node;
    }

    /**
     * @return output format
     */
    public OutputFormat getFormat() {
        return format;
    }

    /**
     * Returns a copy with another JSON tree and the same output format.
     *
     * @param newNode new JSON tree
     * @return new document with the given tree and the same format
     */
    public JsonDocument withNode(@NonNull JsonNode newNode) {
        return new JsonDocument(newNode, format);
    }

    /**
     * Returns a copy with the same JSON tree and another output format.
     *
     * @param newFormat new output format
     * @return new document with the same tree and the given format
     */
    public JsonDocument withFormat(@NonNull OutputFormat newFormat) {
        return new JsonDocument(node, newFormat);
    }
}
