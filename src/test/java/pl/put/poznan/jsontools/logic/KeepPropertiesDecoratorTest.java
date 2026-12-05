package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

public class KeepPropertiesDecoratorTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** Parses JSON written with single quotes, so tests stay readable without text blocks. */
    private static JsonNode json(String singleQuoted) throws JsonProcessingException {
        return MAPPER.readTree(singleQuoted.replace('\'', '"'));
    }

    private static JsonDocument document(String singleQuoted) throws JsonProcessingException {
        return new JsonDocument(json(singleQuoted), OutputFormat.COMPACT);
    }

    private static JsonNode keep(String singleQuoted, String... properties) throws JsonProcessingException {
        JsonTransform transform = new KeepPropertiesDecorator(new IdentityTransform(), Set.of(properties));
        return transform.apply(document(singleQuoted)).getNode();
    }

    @Test
    void keepsOnlyGivenPropertiesInFlatObject() throws Exception {
        JsonNode result = keep("{'a':1,'b':2,'c':3}", "a", "c");

        assertThat(result).isEqualTo(json("{'a':1,'c':3}"));
    }

    @Test
    void keepsGivenPropertiesInNestedObjects() throws Exception {
        JsonNode result = keep("{'user':{'name':'x','age':3},'name':'y','id':1}", "user", "name");

        assertThat(result).isEqualTo(json("{'user':{'name':'x'},'name':'y'}"));
    }

    @Test
    void keepsGivenPropertiesInArraysOfObjects() throws Exception {
        JsonNode result = keep("{'items':[{'id':1,'secret':'x'},{'id':2}]}", "items", "id");

        assertThat(result).isEqualTo(json("{'items':[{'id':1},{'id':2}]}"));
    }

    @Test
    void dropsParentNotOnTheList() throws Exception {
        JsonNode result = keep("{'user':{'name':'x'}}", "name");

        assertThat(result).isEqualTo(json("{}"));
    }

    @Test
    void isCaseSensitive() throws Exception {
        JsonNode result = keep("{'Name':1,'name':2}", "name");

        assertThat(result).isEqualTo(json("{'name':2}"));
    }

    @Test
    void keepsShapeWhenNothingMatches() throws Exception {
        JsonNode result = keep("[{'a':1},{'b':2}]", "z");

        assertThat(result).isEqualTo(json("[{},{}]"));
    }

    @Test
    void keepsOutputFormat() throws Exception {
        JsonDocument input = new JsonDocument(json("{'a':1,'b':2}"), OutputFormat.PRETTY);

        JsonDocument result = new KeepPropertiesDecorator(new IdentityTransform(), Set.of("a")).apply(input);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.PRETTY);
    }

    @Test
    void doesNotModifyInputDocument() throws Exception {
        JsonDocument input = document("{'a':1,'b':{'a':2,'c':3}}");
        JsonNode before = input.getNode().deepCopy();

        JsonDocument result = new KeepPropertiesDecorator(new IdentityTransform(), Set.of("a", "b")).apply(input);

        assertThat(input.getNode()).isEqualTo(before);
        assertThat(result).isNotSameAs(input);
    }

    @Test
    void filtersResultOfInnerTransform() throws Exception {
        JsonTransform addsProperties = document -> {
            ObjectNode node = document.getNode().deepCopy();
            node.put("added", 1);
            node.put("extra", 2);
            return document.withNode(node);
        };

        JsonDocument result =
                new KeepPropertiesDecorator(addsProperties, Set.of("a", "added")).apply(document("{'a':0,'b':0}"));

        assertThat(result.getNode()).isEqualTo(json("{'a':0,'added':1}"));
    }

    @Test
    void copiesGivenProperties() throws Exception {
        Set<String> properties = new HashSet<>(Set.of("a"));
        JsonTransform transform = new KeepPropertiesDecorator(new IdentityTransform(), properties);

        properties.add("b");

        assertThat(transform.apply(document("{'a':1,'b':2}")).getNode()).isEqualTo(json("{'a':1}"));
    }

    @Test
    void rejectsNullProperties() {
        assertThatThrownBy(() -> new KeepPropertiesDecorator(new IdentityTransform(), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullInner() {
        assertThatThrownBy(() -> new KeepPropertiesDecorator(null, Set.of("a")))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Transform must not be null");
    }
}
