package com.cycrilabs.quarkus.velocity.it;

import static io.restassured.RestAssured.get;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class TemplateTest {
    @Test
    void rendersDirectives() {
        assertRendered("directives", "1:x<1>,2:y<2> sum=3");
    }

    @Test
    void callsMethodsOnContextValues() {
        assertRendered("methods", "2 a 3 true v v false x TEXT 4 2 2026 widget");
    }

    @Test
    void parsesNestedTemplate() {
        assertRendered("include", "[part of text]");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ArrayList", "LinkedList", "ArrayDeque", "PriorityQueue", "CopyOnWriteArrayList", "List.of", "Arrays.asList",
            "Stream.toList", "unmodifiableList", "HashSet", "LinkedHashSet", "TreeSet", "Set.of", "HashMap",
            "LinkedHashMap", "TreeMap", "EnumMap", "ConcurrentHashMap", "Map.of", "HashMap.keySet", "HashMap.values"
    })
    void callsMethodsOnCollections(final String type) {
        assertRendered("collection/" + type, "1 false a");
    }

    private static void assertRendered(final String template, final String expected) {
        assertEquals(expected, get("/render/" + template).then().statusCode(200).extract().asString());
    }
}
