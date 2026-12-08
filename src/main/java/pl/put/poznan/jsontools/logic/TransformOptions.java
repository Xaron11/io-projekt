package pl.put.poznan.jsontools.logic;

import java.util.HashSet;
import java.util.Set;
import org.springframework.lang.Nullable;
import pl.put.poznan.jsontools.logic.exception.InvalidTransformOptionsException;

/**
 * Immutable options requested by the client: the names of the enabled transforms
 * and the arguments they need.
 */
public class TransformOptions {
    private static final TransformOptions NONE = new TransformOptions(Set.of(), Set.of(), Set.of());

    /** Names of the enabled transforms, matching the keys of the {@link TransformChainBuilder} registry. */
    private final Set<String> transforms;
    /** Names of the properties kept by the keep transform (case-sensitive). */
    private final Set<String> keepProperties;
    /** Names of the properties removed by the remove transform (case-sensitive). */
    private final Set<String> removeProperties;

    /**
     * @param transforms       names of the enabled transforms
     * @param keepProperties   names of the properties to keep
     * @param removeProperties names of the properties to remove
     */
    private TransformOptions(Set<String> transforms, Set<String> keepProperties, Set<String> removeProperties) {
        this.transforms = Set.copyOf(transforms);
        this.keepProperties = Set.copyOf(keepProperties);
        this.removeProperties = Set.copyOf(removeProperties);
    }

    /**
     * @return options with no transforms enabled
     */
    public static TransformOptions none() {
        return NONE;
    }

    /**
     * @param name transform name, as registered in {@link TransformChainBuilder}
     * @return new options with the given transform also enabled
     */
    public TransformOptions withTransform(String name) {
        final Set<String> enabled = new HashSet<>(transforms);
        enabled.add(name);
        return new TransformOptions(enabled, keepProperties, removeProperties);
    }

    /**
     * Enables the keep transform when the client sent the {@code keep} parameter.
     *
     * @param properties raw property names from the request, or {@code null} if the parameter was not sent
     * @return these options if {@code properties} is {@code null}, otherwise new options with keep enabled
     *     and the trimmed property names (case kept), without blanks and duplicates
     * @throws InvalidTransformOptionsException if the parameter was sent without any property name
     */
    public TransformOptions withKeep(@Nullable String[] properties) {
        if (properties == null) {
            return this;
        }
        final Set<String> keep = normalizeProperties(properties, TransformChainBuilder.KEEP);
        return new TransformOptions(withTransform(TransformChainBuilder.KEEP).transforms, keep, removeProperties);
    }

    /**
     * Enables the remove transform when the client sent the {@code remove} parameter.
     *
     * @param properties raw property names from the request, or {@code null} if the parameter was not sent
     * @return these options if {@code properties} is {@code null}, otherwise new options with remove enabled
     *     and the trimmed property names (case kept), without blanks and duplicates
     * @throws InvalidTransformOptionsException if the parameter was sent without any property name
     */
    public TransformOptions withRemove(@Nullable String[] properties) {
        if (properties == null) {
            return this;
        }
        final Set<String> remove = normalizeProperties(properties, TransformChainBuilder.REMOVE);
        return new TransformOptions(withTransform(TransformChainBuilder.REMOVE).transforms, keepProperties, remove);
    }

    /**
     * Enables the transform matching the {@code format} parameter. One parameter with one value,
     * so minify and pretty cannot be requested together.
     *
     * @param format requested output format, or {@code null} if the parameter was not sent
     * @return these options if {@code format} is {@code null}, otherwise new options
     *     with the matching transform enabled
     * @throws InvalidTransformOptionsException if the format is not supported
     */
    public TransformOptions withFormat(@Nullable String format) {
        if (format == null) {
            return this;
        }
        final String requested = format.strip();
        if (!TransformChainBuilder.MINIFY.equals(requested) && !TransformChainBuilder.PRETTY.equals(requested)) {
            throw new InvalidTransformOptionsException("Parameter format must be one of: minify, pretty");
        }
        return withTransform(requested);
    }

    /**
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
     * @param name transform name
     * @return {@code true} if the transform is enabled
     */
    public boolean isEnabled(String name) {
        return transforms.contains(name);
    }

    /**
     * @return unmodifiable set of enabled transform names
     */
    public Set<String> getTransforms() {
        return transforms;
    }

    /**
     * @return unmodifiable set of the names of the properties to keep (case-sensitive)
     */
    public Set<String> getKeepProperties() {
        return keepProperties;
    }

    /**
     * @return unmodifiable set of the names of the properties to remove (case-sensitive)
     */
    public Set<String> getRemoveProperties() {
        return removeProperties;
    }
}
