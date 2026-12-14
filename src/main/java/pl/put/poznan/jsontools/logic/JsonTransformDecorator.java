package pl.put.poznan.jsontools.logic;

import java.util.Objects;

/**
 * Base decorator: runs the wrapped transform first, then {@link #decorate(JsonDocument)}.
 */
public abstract class JsonTransformDecorator implements JsonTransform {
    /** Wrapped transform, applied before this decorator. */
    private final JsonTransform inner;

    /**
     * Creates a decorator wrapping another transform.
     *
     * @param inner wrapped transform
     */
    protected JsonTransformDecorator(JsonTransform inner) {
        this.inner = Objects.requireNonNull(inner, "Transform must not be null");
    }

    /**
     * Applies the wrapped transform, then this decorator's change.
     *
     * @param document input document
     * @return document after the wrapped transform and this decorator
     */
    @Override
    public final JsonDocument apply(JsonDocument document) {
        JsonDocument transformed = inner.apply(document);
        return decorate(transformed);
    }

    /**
     * Applies this decorator's own change.
     *
     * @param document result of the wrapped transform
     * @return changed document
     */
    protected abstract JsonDocument decorate(JsonDocument document);
}
