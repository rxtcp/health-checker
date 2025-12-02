package io.github.rxtcp.healthchecker.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckTypeTest {

    @Test
    @DisplayName("values(): contains only REST_API in the declared order")
    void values_shouldContainRestApi() {
        // Given

        // When
        CheckType[] values = CheckType.values();

        // Then
        assertEquals(1, values.length);
        assertEquals(CheckType.REST_API, values[0]);
    }

    @Test
    @DisplayName("valueOf(): returns REST_API by name")
    void valueOf_shouldReturnRestApiByName() {
        // Given

        // When
        CheckType result = CheckType.valueOf("REST_API");

        // Then
        assertEquals(CheckType.REST_API, result);
    }
}
