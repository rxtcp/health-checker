package io.github.rxtcp.healthchecker.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HttpMethodTest {

    @Test
    @DisplayName("values(): contains GET, POST, PUT in the declared order")
    void values_shouldContainAllHttpMethodsInDeclaredOrder() {
        // Given

        // When
        HttpMethod[] values = HttpMethod.values();

        // Then
        assertEquals(3, values.length);
        assertEquals(HttpMethod.GET, values[0]);
        assertEquals(HttpMethod.POST, values[1]);
        assertEquals(HttpMethod.PUT, values[2]);
    }

    @Test
    @DisplayName("valueOf(): returns the correct enum by name")
    void valueOf_shouldReturnHttpMethodByName() {
        // Given

        // When
        HttpMethod get = HttpMethod.valueOf("GET");
        HttpMethod post = HttpMethod.valueOf("POST");
        HttpMethod put = HttpMethod.valueOf("PUT");

        // Then
        assertEquals(HttpMethod.GET, get);
        assertEquals(HttpMethod.POST, post);
        assertEquals(HttpMethod.PUT, put);
    }
}
