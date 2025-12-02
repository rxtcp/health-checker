package io.github.rxtcp.healthchecker.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FailureReasonTest {

    @Test
    @DisplayName("values(): contains TIMEOUT, ERROR, HTTP_STATUS_MISMATCH in the declared order")
    void values_shouldContainAllFailureReasonsInDeclaredOrder() {
        // Given

        // When
        FailureReason[] values = FailureReason.values();

        // Then
        assertEquals(3, values.length);
        assertEquals(FailureReason.TIMEOUT, values[0]);
        assertEquals(FailureReason.ERROR, values[1]);
        assertEquals(FailureReason.HTTP_STATUS_MISMATCH, values[2]);
    }

    @Test
    @DisplayName("valueOf(): returns the correct enum by name")
    void valueOf_shouldReturnFailureReasonByName() {
        // Given

        // When
        FailureReason timeout = FailureReason.valueOf("TIMEOUT");
        FailureReason error = FailureReason.valueOf("ERROR");
        FailureReason httpStatusMismatch = FailureReason.valueOf("HTTP_STATUS_MISMATCH");

        // Then
        assertEquals(FailureReason.TIMEOUT, timeout);
        assertEquals(FailureReason.ERROR, error);
        assertEquals(FailureReason.HTTP_STATUS_MISMATCH, httpStatusMismatch);
    }
}
