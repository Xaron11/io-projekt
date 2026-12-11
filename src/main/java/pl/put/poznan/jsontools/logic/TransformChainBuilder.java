package pl.put.poznan.jsontools.logic;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

/**
 * Builds a chain of decorators from request options, in the order of the registry.
 */
public class TransformChainBuilder {
    /** Name of the transform keeping selected properties. */
    public static final String KEEP = "keep";
    /** Name of the transform removing selected properties. */
    public static final String REMOVE = "remove";
    /** Name of the minify transform. */
    public static final String MINIFY = "minify";
    /** Name of the pretty transform. */
    public static final String PRETTY = "pretty";

    private final Map<String, TransformFactory> registry;

    /**
     * @param registry transform names mapped to decorator factories (copied, order kept)
     */
    public TransformChainBuilder(Map<String, TransformFactory> registry) {
        this.registry = Collections.unmodifiableMap(new LinkedHashMap<>(registry));
    }

    /**
     * @param options request options
     * @return chain of enabled transforms
     * @throws InvalidTransformOptionsException if minify and pretty or keep and remove are both enabled
     * @throws IllegalStateException if an enabled transform is not registered (programming error)
     */
    public JsonTransform build(TransformOptions options) {
        final Set<String> unregistered = new TreeSet<>();
        JsonTransform chain = new IdentityTransform();

        for (String option : options.getTransforms()) {
            if (!registry.containsKey(option)) {
                unregistered.add(option);
            }
        }
        if (!unregistered.isEmpty()) {
            throw new IllegalStateException("Transforms not registered: " + String.join(", ", unregistered));
        }
        if (options.isEnabled(MINIFY) && options.isEnabled(PRETTY)) {
            throw new InvalidTransformOptionsException("Transforms minify and pretty cannot be used together");
        }
        if (options.isEnabled(KEEP) && options.isEnabled(REMOVE)) {
            throw new InvalidTransformOptionsException("Transforms keep and remove cannot be used together");
        }

        for (Map.Entry<String, TransformFactory> entry : registry.entrySet()) {
            if (options.isEnabled(entry.getKey())) {
                chain = entry.getValue().create(chain, options);
            }
        }
        return chain;
    }

    /**
     * Registry of all transforms. Register filters (keep, remove) before minify and pretty.
     *
     * @return builder with the default registry
     */
    public static TransformChainBuilder withDefaultTransforms() {
        final Map<String, TransformFactory> registry = new LinkedHashMap<>();
        registry.put(KEEP, (inner, options) -> new KeepPropertiesDecorator(inner, options.getKeepProperties()));
        registry.put(REMOVE, (inner, options) -> new RemovePropertiesDecorator(inner, options.getRemoveProperties()));
        registry.put(MINIFY, (inner, options) -> new MinifyDecorator(inner));
        registry.put(PRETTY, (inner, options) -> new PrettyDecorator(inner));
        return new TransformChainBuilder(registry);
    }
}
