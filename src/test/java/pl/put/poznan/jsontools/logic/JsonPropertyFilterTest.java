package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

public class JsonPropertyFilterTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Predicate<String> WITHOUT_SECRET = name -> !name.equals("secret");

    /** Parses JSON written with single quotes, so tests stay readable without text blocks. */
    private static JsonNode json(String singleQuoted) throws JsonProcessingException {
        return MAPPER.readTree(singleQuoted.replace('\'', '"'));
    }

    @Test
    void removesRejectedPropertiesFromFlatObject() throws Exception {
        JsonNode input = json("{'a':1,'secret':2,'b':'x'}");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(result).isEqualTo(json("{'a':1,'b':'x'}"));
    }

    @Test
    void filtersNestedObjects() throws Exception {
        JsonNode input = json("{'a':{'secret':1,'b':{'secret':2,'c':3}}}");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(result).isEqualTo(json("{'a':{'b':{'c':3}}}"));
    }

    @Test
    void filtersObjectsInsideArrays() throws Exception {
        JsonNode input = json("{'items':[{'id':1,'secret':'x'},{'id':2,'secret':'y'}]}");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(result).isEqualTo(json("{'items':[{'id':1},{'id':2}]}"));
    }

    @Test
    void filtersArraysNestedInArrays() throws Exception {
        JsonNode input = json("[[{'secret':1,'a':2}],[[{'secret':3}]]]");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(result).isEqualTo(json("[[{'a':2}],[[{}]]]"));
    }

    @Test
    void keepsArraysOfValuesUnchanged() throws Exception {
        JsonNode input = json("{'list':[1,'secret',true,null]}");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(result).isEqualTo(input);
    }

    @Test
    void removesWholeSubtreeOfRejectedProperty() throws Exception {
        JsonNode input = json("{'a':1,'secret':{'b':[{'c':2}]}}");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(result).isEqualTo(json("{'a':1}"));
    }

    @Test
    void doesNotVisitPropertiesOfRejectedSubtree() throws Exception {
        JsonNode input = json("{'a':1,'secret':{'b':2}}");
        List<String> visited = new ArrayList<>();

        JsonPropertyFilter.filter(input, name -> {
            visited.add(name);
            return !name.equals("secret");
        });

        assertThat(visited).containsExactly("a", "secret");
    }

    @Test
    void keepPredicateKeepsOnlyListedPropertiesAtEveryDepth() throws Exception {
        JsonNode input = json("{'user':{'name':'x','age':3},'name':'y','id':1}");
        Set<String> keep = Set.of("user", "name");

        JsonNode result = JsonPropertyFilter.filter(input, keep::contains);

        assertThat(result).isEqualTo(json("{'user':{'name':'x'},'name':'y'}"));
    }

    @Test
    void keepPredicateDropsParentNotOnTheList() throws Exception {
        JsonNode input = json("{'user':{'name':'x'}}");

        JsonNode result = JsonPropertyFilter.filter(input, Set.of("name")::contains);

        assertThat(result).isEqualTo(json("{}"));
    }

    @Test
    void rejectingEverythingLeavesEmptyContainers() throws Exception {
        JsonNode input = json("{'a':1,'b':[{'c':2}]}");

        assertThat(JsonPropertyFilter.filter(input, name -> false)).isEqualTo(json("{}"));
        assertThat(JsonPropertyFilter.filter(json("[{'a':1},{'b':2}]"), name -> false))
                .isEqualTo(json("[{},{}]"));
    }

    @Test
    void acceptingEverythingReturnsEqualTree() throws Exception {
        JsonNode input = json("{'a':1,'b':{'c':[1,{'d':null}]},'e':[]}");

        JsonNode result = JsonPropertyFilter.filter(input, name -> true);

        assertThat(result).isEqualTo(input);
    }

    @Test
    void returnsValueRootUnchanged() throws Exception {
        for (String value : new String[] {"42", "'secret'", "true", "null", "1.5"}) {
            JsonNode input = json(value);

            assertThat(JsonPropertyFilter.filter(input, WITHOUT_SECRET)).isEqualTo(input);
        }
    }

    @Test
    void handlesEmptyObjectAndArray() throws Exception {
        assertThat(JsonPropertyFilter.filter(json("{}"), WITHOUT_SECRET)).isEqualTo(json("{}"));
        assertThat(JsonPropertyFilter.filter(json("[]"), WITHOUT_SECRET)).isEqualTo(json("[]"));
    }

    @Test
    void doesNotModifyInput() throws Exception {
        JsonNode input = json("{'a':1,'secret':2,'nested':{'secret':3,'b':[{'secret':4,'c':5}]}}");
        JsonNode before = input.deepCopy();

        JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(input).isEqualTo(before);
    }

    @Test
    void resultDoesNotShareContainersWithInput() throws Exception {
        JsonNode input = json("{'nested':{'a':1},'list':[{'b':2}]}");

        JsonNode result = JsonPropertyFilter.filter(input, name -> true);

        assertThat(result).isNotSameAs(input);
        assertThat(result.get("nested")).isNotSameAs(input.get("nested"));
        assertThat(result.get("list")).isNotSameAs(input.get("list"));
        assertThat(result.get("list").get(0)).isNotSameAs(input.get("list").get(0));
    }

    @Test
    void keepsPropertyOrder() throws Exception {
        JsonNode input = json("{'z':1,'secret':0,'a':2,'m':3}");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        List<String> names = new ArrayList<>();
        result.fieldNames().forEachRemaining(names::add);
        assertThat(names).containsExactly("z", "a", "m");
    }

    @Test
    void keepsArrayOrder() throws Exception {
        JsonNode input = json("[{'v':3},{'v':1},{'v':2}]");

        JsonNode result = JsonPropertyFilter.filter(input, WITHOUT_SECRET);

        assertThat(result).isEqualTo(json("[{'v':3},{'v':1},{'v':2}]"));
    }

    @Test
    void rejectsNullNode() {
        assertThatThrownBy(() -> JsonPropertyFilter.filter(null, WITHOUT_SECRET))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Node must not be null");
    }

    @Test
    void rejectsNullPredicate() {
        JsonNode node = JsonNodeFactory.instance.objectNode();

        assertThatThrownBy(() -> JsonPropertyFilter.filter(node, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Predicate must not be null");
    }
}
