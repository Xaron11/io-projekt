package pl.put.poznan.jsontools.logic;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Options requested by the client: normalized (trimmed, lower-case) transform names
 * and the trimmed names of the properties to keep.
 */
public class TransformOptions {
    private final Set<String> transforms;
    private final Set<String> keepProperties;

    /**
     * @param transforms     normalized transform names
     * @param keepProperties trimmed property names
     */
    private TransformOptions(Set<String> transforms, Set<String> keepProperties) {
        this.transforms = Set.copyOf(transforms);
        this.keepProperties = Set.copyOf(keepProperties);
    }

    /**
     * @param names raw transform names from the request
     * @return options with normalized names, without blanks and duplicates, and no properties to keep
     */
    public static TransformOptions fromNames(String[] names) {
        return of(names, new String[] {});
    }

    /**
     * @param names          raw transform names from the request
     * @param keepProperties raw names of the properties to keep
     * @return options with normalized transform names and trimmed property names (case kept),
     *     both without blanks and duplicates
     */
    public static TransformOptions of(String[] names, String[] keepProperties) {
        final Set<String> transformsFromNames = new HashSet<>();
        for (String name : names) {
            if (name.isBlank()) {
                continue;
            }
            transformsFromNames.add(name.strip().toLowerCase(Locale.ROOT));
        }

        final Set<String> keepFromNames = new HashSet<>();
        for (String property : keepProperties) {
            if (property.isBlank()) {
                continue;
            }
            keepFromNames.add(property.strip());
        }
        return new TransformOptions(transformsFromNames, keepFromNames);
    }

    /**
     * @param name lower-case transform name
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
