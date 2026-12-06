package pl.put.poznan.jsontools.logic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.put.poznan.jsontools.JsonFixtures.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

public class RemovePropertiesDecoratorTest {

    private static JsonDocument document(String singleQuoted) {
        return new JsonDocument(json(singleQuoted), OutputFormat.COMPACT);
    }

    private static JsonNode remove(String singleQuoted, String... properties) {
        JsonTransform transform = new RemovePropertiesDecorator(new IdentityTransform(), Set.of(properties));
        return transform.apply(document(singleQuoted)).getNode();
    }

    @Test
    void removesGivenPropertiesFromFlatObject() {
        JsonNode result = remove("{'a':1,'b':2,'c':3}", "a", "c");

        assertThat(result).isEqualTo(json("{'b':2}"));
    }

    @Test
    void removesGivenPropertiesFromNestedObjects() {
        JsonNode result = remove("{'user':{'name':'x','age':3},'name':'y','id':1}", "name");

        assertThat(result).isEqualTo(json("{'user':{'age':3},'id':1}"));
    }

    @Test
    void removesGivenPropertiesFromArraysOfObjects() {
        JsonNode result = remove("{'items':[{'id':1,'secret':'x'},{'id':2}]}", "secret");

        assertThat(result).isEqualTo(json("{'items':[{'id':1},{'id':2}]}"));
    }

    @Test
    void removesParentWithItsWholeSubtree() {
        JsonNode result = remove("{'user':{'name':'x','address':{'city':'y'}},'id':1}", "user");

        assertThat(result).isEqualTo(json("{'id':1}"));
    }

    @Test
    void leavesDocumentUnchangedWhenNothingMatches() {
        JsonNode result = remove("{'a':1,'b':[1,'x',true,null,{'c':2}]}", "z");

        assertThat(result).isEqualTo(json("{'a':1,'b':[1,'x',true,null,{'c':2}]}"));
    }

    @Test
    void keepsShapeOfRootArrayAndValues() {
        JsonNode result = remove("[{'a':1},{'a':2,'b':3},5,'x']", "a");

        assertThat(result).isEqualTo(json("[{},{'b':3},5,'x']"));
    }

    @Test
    void isCaseSensitive() {
        JsonNode result = remove("{'Name':1,'name':2}", "name");

        assertThat(result).isEqualTo(json("{'Name':1}"));
    }

    @Test
    void keepsOutputFormat() {
        JsonDocument input = new JsonDocument(json("{'a':1,'b':2}"), OutputFormat.PRETTY);

        JsonDocument result = new RemovePropertiesDecorator(new IdentityTransform(), Set.of("a")).apply(input);

        assertThat(result.getFormat()).isEqualTo(OutputFormat.PRETTY);
    }

    @Test
    void doesNotModifyInputDocument() {
        JsonDocument input = document("{'a':1,'b':{'a':2,'c':3}}");
        JsonNode before = input.getNode().deepCopy();

        JsonDocument result = new RemovePropertiesDecorator(new IdentityTransform(), Set.of("a")).apply(input);

        assertThat(input.getNode()).isEqualTo(before);
        assertThat(result).isNotSameAs(input);
    }

    @Test
    void filtersResultOfInnerTransform() {
        JsonTransform addsProperty = document -> {
            ObjectNode node = document.getNode().deepCopy();
            node.put("added", 1);
            return document.withNode(node);
        };

        JsonDocument result = new RemovePropertiesDecorator(addsProperty, Set.of("added")).apply(document("{'a':0}"));

        assertThat(result.getNode()).isEqualTo(json("{'a':0}"));
    }

    @Test
    void copiesGivenProperties() {
        Set<String> properties = new HashSet<>(Set.of("a"));
        JsonTransform transform = new RemovePropertiesDecorator(new IdentityTransform(), properties);

        properties.add("b");

        assertThat(transform.apply(document("{'a':1,'b':2}")).getNode()).isEqualTo(json("{'b':2}"));
    }

    @Test
    void rejectsNullProperties() {
        assertThatThrownBy(() -> new RemovePropertiesDecorator(new IdentityTransform(), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsNullInner() {
        assertThatThrownBy(() -> new RemovePropertiesDecorator(null, Set.of("a")))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Transform must not be null");
    }
}
