package io.github.rxtcp.healthchecker.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckRunStatusTest {

    @Test
    @DisplayName("values(): contains PROCESSING, SUCCEEDED, FAILED in the declared order")
    void values_shouldContainAllStatusesInDeclaredOrder() {
        // Given

        // When
        CheckRunStatus[] values = CheckRunStatus.values();

        // Then
        assertEquals(3, values.length);
        assertEquals(CheckRunStatus.PROCESSING, values[0]);
        assertEquals(CheckRunStatus.SUCCEEDED, values[1]);
        assertEquals(CheckRunStatus.FAILED, values[2]);
    }

    @Test
    @DisplayName("valueOf(): returns the correct enum by name")
    void valueOf_shouldReturnEnumByName() {
        // Given

        // When
        CheckRunStatus processing = CheckRunStatus.valueOf("PROCESSING");
        CheckRunStatus succeeded = CheckRunStatus.valueOf("SUCCEEDED");
        CheckRunStatus failed = CheckRunStatus.valueOf("FAILED");

        // Then
        assertEquals(CheckRunStatus.PROCESSING, processing);
        assertEquals(CheckRunStatus.SUCCEEDED, succeeded);
        assertEquals(CheckRunStatus.FAILED, failed);
    }
}
