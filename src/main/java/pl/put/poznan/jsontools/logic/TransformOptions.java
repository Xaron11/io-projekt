package pl.put.poznan.jsontools.logic;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.lang.Nullable;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

/**
 * Immutable options requested by the client: the enabled transforms and the arguments they need.
 */
public class TransformOptions {
    /** Shared instance with no transforms enabled. */
    private static final TransformOptions NONE = new TransformOptions(Set.of(), Map.of());
    /** Transforms selected by the {@code format} parameter. */
    private static final List<TransformType> FORMATS = List.of(TransformType.MINIFY, TransformType.PRETTY);
    /** Groups of transforms of which at most one can be enabled. */
    private static final List<List<TransformType>> EXCLUSIVE = List.of(
            List.of(TransformType.KEEP, TransformType.REMOVE), List.of(TransformType.MINIFY, TransformType.PRETTY));

    /** Enabled transforms. */
    private final Set<TransformType> transforms;
    /** Arguments of the enabled transforms that take any, e.g. property names for keep and remove. */
    private final Map<TransformType, Set<String>> arguments;

    /**
     * Creates options holding immutable copies of the given collections.
     *
     * @param transforms enabled transforms
     * @param arguments  arguments of the enabled transforms
     */
    private TransformOptions(Set<TransformType> transforms, Map<TransformType, Set<String>> arguments) {
        this.transforms = Set.copyOf(transforms);
        final Map<TransformType, Set<String>> copy = new EnumMap<>(TransformType.class);
        arguments.forEach((type, values) -> copy.put(type, Set.copyOf(values)));
        this.arguments = Map.copyOf(copy);
    }

    /**
     * Returns the starting options, with no transforms enabled.
     *
     * @return options with no transforms enabled
     */
    public static TransformOptions none() {
        return NONE;
    }

    /**
     * Enables a transform, checking that it does not exclude an already enabled one.
     *
     * @param type transform to enable
     * @return new options with the given transform also enabled
     * @throws InvalidTransformOptionsException if a transform that excludes this one is already enabled
     */
    private TransformOptions withTransform(TransformType type) {
        for (List<TransformType> group : EXCLUSIVE) {
            if (!group.contains(type)) {
                continue;
            }
            for (TransformType other : group) {
                if (other != type && isEnabled(other)) {
                    throw new InvalidTransformOptionsException("Transforms "
                            + group.stream().map(TransformType::getName).collect(Collectors.joining(" and "))
                            + " cannot be used together");
                }
            }
        }
        final Set<TransformType> enabled = EnumSet.of(type);
        enabled.addAll(transforms);
        return new TransformOptions(enabled, arguments);
    }

    /**
     * Enables the keep transform when the client sent the {@code keep} parameter.
     *
     * @param properties raw property names from the request, or {@code null} if the parameter was not sent
     * @return these options if {@code properties} is {@code null}, otherwise new options with keep enabled
     *     and the trimmed property names (case kept), without blanks and duplicates
     * @throws InvalidTransformOptionsException if the parameter was sent without any property name
     *     or remove is already enabled
     */
    public TransformOptions withKeep(@Nullable String[] properties) {
        return withProperties(TransformType.KEEP, properties);
    }

    /**
     * Enables the remove transform when the client sent the {@code remove} parameter.
     *
     * @param properties raw property names from the request, or {@code null} if the parameter was not sent
     * @return these options if {@code properties} is {@code null}, otherwise new options with remove enabled
     *     and the trimmed property names (case kept), without blanks and duplicates
     * @throws InvalidTransformOptionsException if the parameter was sent without any property name
     *     or keep is already enabled
     */
    public TransformOptions withRemove(@Nullable String[] properties) {
        return withProperties(TransformType.REMOVE, properties);
    }

    /**
     * Enables the transform matching the {@code format} parameter.
     *
     * @param format requested output format, or {@code null} if the parameter was not sent
     * @return these options if {@code format} is {@code null}, otherwise new options
     *     with the matching transform enabled
     * @throws InvalidTransformOptionsException if the format is not supported or another format is already enabled
     */
    public TransformOptions withFormat(@Nullable String format) {
        if (format == null) {
            return this;
        }
        final String requested = format.strip();
        for (TransformType type : FORMATS) {
            if (type.getName().equals(requested)) {
                return withTransform(type);
            }
        }
        throw new InvalidTransformOptionsException("Parameter format must be one of: minify, pretty");
    }

    /**
     * Enables a transform that takes property names, when its request parameter was sent.
     *
     * @param type       transform that takes property names
     * @param properties raw property names from the request, or {@code null} if the parameter was not sent
     * @return these options if {@code properties} is {@code null}, otherwise new options
     *     with the transform enabled and its normalized property names
     * @throws InvalidTransformOptionsException if no property name is left or an exclusive transform is enabled
     */
    private TransformOptions withProperties(TransformType type, @Nullable String[] properties) {
        if (properties == null) {
            return this;
        }
        final Map<TransformType, Set<String>> newArguments = new EnumMap<>(TransformType.class);
        newArguments.putAll(arguments);
        newArguments.put(type, normalizeProperties(properties, type.getName()));
        return new TransformOptions(withTransform(type).transforms, newArguments);
    }

    /**
     * Cleans up the property names sent in a request parameter.
     *
     * @param properties raw property names from the request
     * @param parameter  name of the request parameter, for the error message
     * @return trimmed names (case kept), without blanks and duplicates
     * @throws InvalidTransformOptionsException if no property name is left
     */
    private static Set<String> normalizeProperties(String[] properties, String parameter) {
        final Set<String> result = new HashSet<>();
        for (String property : properties) {
            if (property.isBlank()) {
                continue;
            }
            result.add(property.strip());
        }
        if (result.isEmpty()) {
            throw new InvalidTransformOptionsException("Parameter " + parameter + " requires at least one property");
        }
        return result;
    }

    /**
     * Checks whether a transform is enabled.
     *
     * @param type transform
     * @return {@code true} if the transform is enabled
     */
    public boolean isEnabled(TransformType type) {
        return transforms.contains(type);
    }

    /**
     * @return unmodifiable set of enabled transforms
     */
    public Set<TransformType> getTransforms() {
        return transforms;
    }

    /**
     * @param type transform
     * @return unmodifiable set of the transform's arguments, empty if it has none
     */
    public Set<String> getArguments(TransformType type) {
        return arguments.getOrDefault(type, Set.of());
    }
}
