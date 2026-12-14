package pl.put.poznan.jsontools.logic;

import java.util.Set;
import org.springframework.lang.NonNull;

/**
 * Removes the given properties from every JSON object, at any depth.
 */
public class RemovePropertiesDecorator extends JsonTransformDecorator {
    /** Names of the properties to remove. */
    private final Set<String> properties;

    /**
     * Creates a remove decorator wrapping another transform.
     *
     * @param inner      wrapped transform
     * @param properties names of the properties to remove (case-sensitive)
     */
    public RemovePropertiesDecorator(@NonNull JsonTransform inner, @NonNull Set<String> properties) {
        super(inner);
        this.properties = Set.copyOf(properties);
    }

    /**
     * Removes the listed properties, at any depth.
     *
     * @param document result of the wrapped transform
     * @return document whose objects no longer contain the given properties
     */
    @Override
    protected JsonDocument decorate(JsonDocument document) {
        return document.withNode(JsonPropertyFilter.filter(document.getNode(), name -> !properties.contains(name)));
    }
}
