package pl.put.poznan.jsontools.logic;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

/**
 * Builds a chain of decorators from request options, in the declaration order of {@link TransformType}.
 */
public class TransformChainBuilder {
    private final Map<TransformType, TransformFactory> registry;

    /**
     * @param registry transforms mapped to decorator factories (copied)
     */
    public TransformChainBuilder(Map<TransformType, TransformFactory> registry) {
        final Map<TransformType, TransformFactory> copy = new EnumMap<>(TransformType.class);
        copy.putAll(registry);
        this.registry = Collections.unmodifiableMap(copy);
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
        for (TransformType option : options.getTransforms()) {
            if (!registry.containsKey(option)) {
                unregistered.add(option.getName());
            }
        }
        if (!unregistered.isEmpty()) {
            throw new IllegalStateException("Transforms not registered: " + String.join(", ", unregistered));
        }
        if (options.isEnabled(TransformType.MINIFY) && options.isEnabled(TransformType.PRETTY)) {
            throw new InvalidTransformOptionsException("Transforms minify and pretty cannot be used together");
        }
        if (options.isEnabled(TransformType.KEEP) && options.isEnabled(TransformType.REMOVE)) {
            throw new InvalidTransformOptionsException("Transforms keep and remove cannot be used together");
        }
        for (Map.Entry<TransformType, TransformFactory> entry : registry.entrySet()) {
            if (options.isEnabled(entry.getKey())) {
                chain = entry.getValue().create(chain, options);
            }
        }
        return chain;
    }

    /**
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
