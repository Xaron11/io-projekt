package pl.put.poznan.jsontools.logic;

import org.springframework.lang.NonNull;

/**
 * Decorator that sets the output format of a {@link JsonDocument} to {@link OutputFormat#PRETTY}.
 */
public class PrettyDecorator extends JsonTransformDecorator {

    /**
     * Creates a pretty decorator wrapping another transform.
     *
     * @param inner wrapped transform
     */
    public PrettyDecorator(@NonNull JsonTransform inner) {
        super(inner);
    }

    /**
     * Switches the document output format to {@link OutputFormat#PRETTY} without mutating the JSON tree.
     *
     * @param document result of the wrapped transform
     * @return document with {@link OutputFormat#PRETTY}
     */
    @Override
    protected JsonDocument decorate(JsonDocument document) {
        return document.withFormat(OutputFormat.PRETTY);
    }
}
