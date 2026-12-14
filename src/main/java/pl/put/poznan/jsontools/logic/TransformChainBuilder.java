package pl.put.poznan.jsontools.logic;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Builds a chain of decorators from request options, in the declaration order of {@link TransformType}.
 */
public class TransformChainBuilder {
    /** Logger of this builder. */
    private static final Logger logger = LoggerFactory.getLogger(TransformChainBuilder.class);
    /** Decorator factory for each supported transform. */
    private final Map<TransformType, TransformFactory> registry;

    /**
     * Creates a builder that knows the given transforms.
     *
     * @param registry transforms mapped to decorator factories (copied)
     */
    public TransformChainBuilder(Map<TransformType, TransformFactory> registry) {
        final Map<TransformType, TransformFactory> copy = new EnumMap<>(TransformType.class);
        copy.putAll(registry);
        this.registry = Collections.unmodifiableMap(copy);
    }

    /**
     * Builds the chain of decorators for the enabled transforms.
     *
     * @param options request options, already validated
     * @return chain of enabled transforms
     * @throws IllegalStateException if an enabled transform is not registered (programming error)
     */
    public JsonTransform build(TransformOptions options) {
        final Set<String> unregistered = new TreeSet<>();
        JsonTransform chain = new IdentityTransform();
        for (TransformType option : options.getTransforms()) {
            if (!registry.containsKey(option)) {
                unregistered.add(option.getName());
            }
        }
        if (!unregistered.isEmpty()) {
            throw new IllegalStateException("Transforms not registered: " + String.join(", ", unregistered));
        }
        for (Map.Entry<TransformType, TransformFactory> entry : registry.entrySet()) {
            if (options.isEnabled(entry.getKey())) {
                logger.debug("Adding transform: {}", entry.getKey().getName());
                chain = entry.getValue().create(chain, options);
            }
        }
        return chain;
    }

    /**
     * Creates a builder that knows every transform supported by the API.
     *
     * @return builder with all transforms registered
     */
    public static TransformChainBuilder withDefaultTransforms() {
        final Map<TransformType, TransformFactory> registry = new EnumMap<>(TransformType.class);
        registry.put(
                TransformType.KEEP,
                (inner, options) -> new KeepPropertiesDecorator(inner, options.getArguments(TransformType.KEEP)));
        registry.put(
                TransformType.REMOVE,
                (inner, options) -> new RemovePropertiesDecorator(inner, options.getArguments(TransformType.REMOVE)));
        registry.put(TransformType.MINIFY, (inner, options) -> new MinifyDecorator(inner));
        registry.put(TransformType.PRETTY, (inner, options) -> new PrettyDecorator(inner));
        return new TransformChainBuilder(registry);
    }
}
