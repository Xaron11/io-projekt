package pl.put.poznan.jsontools.logic;

import org.springframework.lang.NonNull;

/**
 * Decorator that sets the output format of a {@link JsonDocument} to {@link OutputFormat#COMPACT}.
 */
public class MinifyDecorator extends JsonTransformDecorator {

    /**
     * Creates a minify decorator wrapping another transform.
     *
     * @param inner wrapped transform
     */
    public MinifyDecorator(@NonNull JsonTransform inner) {
        super(inner);
    }

    /**
     * Switches the document output format to {@link OutputFormat#COMPACT} without mutating the JSON tree.
     *
     * @param document result of the wrapped transform
     * @return document with {@link OutputFormat#COMPACT}
     */
    @Override
    protected JsonDocument decorate(JsonDocument document) {
        return document.withFormat(OutputFormat.COMPACT);
    }
}
