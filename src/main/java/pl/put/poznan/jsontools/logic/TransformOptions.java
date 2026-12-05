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
    private static final TransformOptions NONE = new TransformOptions(Set.of(), Set.of());

    /** Names of the enabled transforms, matching the keys of the {@link TransformChainBuilder} registry. */
    private final Set<String> transforms;
    /** Names of the properties kept by the keep transform (case-sensitive). */
    private final Set<String> keepProperties;

    /**
     * @param transforms     names of the enabled transforms
     * @param keepProperties names of the properties to keep
     */
    private TransformOptions(Set<String> transforms, Set<String> keepProperties) {
        this.transforms = Set.copyOf(transforms);
        this.keepProperties = Set.copyOf(keepProperties);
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
        return new TransformOptions(enabled, keepProperties);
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

        final Set<String> keep = new HashSet<>();
        for (String property : properties) {
            if (property.isBlank()) {
                continue;
            }
            keep.add(property.strip());
        }
        if (keep.isEmpty()) {
            throw new InvalidTransformOptionsException("Parameter keep requires at least one property");
        }
        return new TransformOptions(withTransform(TransformChainBuilder.KEEP).transforms, keep);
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
}
