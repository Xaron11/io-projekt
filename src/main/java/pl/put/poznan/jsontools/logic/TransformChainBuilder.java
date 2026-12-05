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
     * @throws InvalidTransformOptionsException if a transform is unknown, minify and pretty are both enabled,
     *     or keep is enabled without properties (or properties are given without keep)
     */
    public JsonTransform build(TransformOptions options) {
        final Set<String> unknownOptions = new TreeSet<>();
        JsonTransform chain = new IdentityTransform();

        for (String option : options.getTransforms()) {
            if (!registry.containsKey(option)) {
                unknownOptions.add(option);
            }
        }
        if (!unknownOptions.isEmpty()) {
            throw new InvalidTransformOptionsException("Unknown transforms: " + String.join(", ", unknownOptions));
        }
        if (options.isEnabled(MINIFY) && options.isEnabled(PRETTY)) {
            throw new InvalidTransformOptionsException("Transforms minify and pretty cannot be used together");
        }
        final boolean hasKeepProperties = !options.getKeepProperties().isEmpty();
        if (options.isEnabled(KEEP) && !hasKeepProperties) {
            throw new InvalidTransformOptionsException("Transform keep requires at least one property in keep");
        }
        if (!options.isEnabled(KEEP) && hasKeepProperties) {
            throw new InvalidTransformOptionsException("Parameter keep requires transform keep");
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
        return new TransformChainBuilder(registry);
    }
}
