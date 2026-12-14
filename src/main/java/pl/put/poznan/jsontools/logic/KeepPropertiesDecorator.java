package pl.put.poznan.jsontools.logic;

import java.util.Set;
import org.springframework.lang.NonNull;

/**
 * Keeps only the given properties in every JSON object, at any depth.
 */
public class KeepPropertiesDecorator extends JsonTransformDecorator {
    /** Names of the properties to keep. */
    private final Set<String> properties;

    /**
     * Creates a keep decorator wrapping another transform.
     *
     * @param inner      wrapped transform
     * @param properties names of the properties to keep (case-sensitive)
     */
    public KeepPropertiesDecorator(@NonNull JsonTransform inner, @NonNull Set<String> properties) {
        super(inner);
        this.properties = Set.copyOf(properties);
    }

    /**
     * Removes every property not on the list, at any depth.
     *
     * @param document result of the wrapped transform
     * @return document whose objects contain only the given properties
     */
    @Override
    protected JsonDocument decorate(JsonDocument document) {
        return document.withNode(JsonPropertyFilter.filter(document.getNode(), properties::contains));
    }
}
