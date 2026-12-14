package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import org.springframework.lang.NonNull;

/**
 * Recursively walks a JSON tree and keeps only the object properties accepted by a predicate.
 * Shared by the keep and remove filters.
 */
public final class JsonPropertyFilter {

    /** Utility class, not instantiated. */
    private JsonPropertyFilter() {}

    /**
     * Filters the properties of every object in the tree.
     *
     * @param node root of the JSON tree, not modified
     * @param keepProperty returns {@code true} for property names that should stay
     * @return new tree of the same shape, without rejected properties at any depth
     */
    public static JsonNode filter(@NonNull JsonNode node, @NonNull Predicate<String> keepProperty) {
        Objects.requireNonNull(node, "Node must not be null");
        Objects.requireNonNull(keepProperty, "Predicate must not be null");

        if (node.isObject()) {
            return filterObject(node, keepProperty);
        }
        if (node.isArray()) {
            return filterArray(node, keepProperty);
        }
        return node; // value nodes (text, number, boolean, null) are immutable
    }

    /**
     * Filters the properties of a JSON object and of the values inside it.
     *
     * @param object JSON object, not modified
     * @param keepProperty returns {@code true} for property names that should stay
     * @return new object with the accepted properties, their values filtered recursively
     */
    private static ObjectNode filterObject(JsonNode object, Predicate<String> keepProperty) {
        final ObjectNode result = JsonNodeFactory.instance.objectNode();
        final Iterator<Map.Entry<String, JsonNode>> fields = object.fields();
        while (fields.hasNext()) {
            final Map.Entry<String, JsonNode> field = fields.next();
            if (keepProperty.test(field.getKey())) {
                result.set(field.getKey(), filter(field.getValue(), keepProperty));
            }
        }
        return result;
    }

    /**
     * Filters every element of a JSON array.
     *
     * @param array JSON array, not modified
     * @param keepProperty returns {@code true} for property names that should stay
     * @return new array with every element filtered recursively
     */
    private static ArrayNode filterArray(JsonNode array, Predicate<String> keepProperty) {
        final ArrayNode result = JsonNodeFactory.instance.arrayNode();
        for (JsonNode element : array) {
            result.add(filter(element, keepProperty));
        }
        return result;
    }
}
