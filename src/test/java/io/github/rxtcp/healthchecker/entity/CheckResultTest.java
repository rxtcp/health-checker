package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.domain.CheckRunStatus;
import io.github.rxtcp.healthchecker.domain.FailureReason;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckResultTest {

    @Test
    @DisplayName("builder(): builds a new CheckResult with all fields")
    void builder_shouldBuildNewCheckResultWithAllFields() {
        // Given
        Check check = new Check();
        check.setId(100L);
        LocalDateTime startedAt = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime finishedAt = LocalDateTime.of(2024, 1, 1, 10, 5);

        // When
        CheckResult result = CheckResult.builder()
                .id(1L)
                .check(check)
                .startedAt(startedAt)
                .finishedAt(finishedAt)
                .status(CheckRunStatus.SUCCEEDED)
                .failureReason(FailureReason.TIMEOUT)
                .details("details")
                .build();

        // Then
        assertEquals(1L, result.id());
        assertSame(check, result.getCheck());
        assertEquals(startedAt, result.getStartedAt());
        assertEquals(finishedAt, result.getFinishedAt());
        assertEquals(CheckRunStatus.SUCCEEDED, result.getStatus());
        assertEquals(FailureReason.TIMEOUT, result.getFailureReason());
        assertEquals("details", result.getDetails());
    }

    @Test
    @DisplayName("builder(existing): modifies and returns the same CheckResult instance")
    void builderWithExisting_shouldModifyAndReturnSameInstance() {
        // Given
        CheckResult original = new CheckResult();
        original.setId(10L);
        original.setDetails("old");
        original.setStatus(CheckRunStatus.FAILED);
        original.setFailureReason(FailureReason.ERROR);

        // When
        CheckResult result = CheckResult.builder(original)
                .details("new")
                .status(CheckRunStatus.SUCCEEDED)
                .failureReason(null)
                .build();

        // Then
        assertSame(original, result);
        assertEquals(10L, original.id());
        assertEquals("new", original.getDetails());
        assertEquals(CheckRunStatus.SUCCEEDED, original.getStatus());
        assertNull(original.getFailureReason());
    }

    @Test
    @DisplayName("markSucceeded: sets status SUCCEEDED, clears failureReason and sets details")
    void markSucceeded_shouldSetSucceededAndClearFailureReasonAndSetDetails() {
        // Given
        CheckResult result = new CheckResult();
        result.setStatus(CheckRunStatus.FAILED);
        result.setFailureReason(FailureReason.ERROR);
        result.setDetails("old");

        // When
        result.markSucceeded("ok");

        // Then
        assertEquals(CheckRunStatus.SUCCEEDED, result.getStatus());
        assertNull(result.getFailureReason());
        assertEquals("ok", result.getDetails());
    }

    @Test
    @DisplayName("markTimeoutFailure: sets FAILED, TIMEOUT and details")
    void markTimeoutFailure_shouldSetFailedTimeoutAndDetails() {
        // Given
        CheckResult result = new CheckResult();
        result.setStatus(CheckRunStatus.SUCCEEDED);
        result.setFailureReason(null);
        result.setDetails("prev");

        // When
        result.markTimeoutFailure("timeout");

        // Then
        assertEquals(CheckRunStatus.FAILED, result.getStatus());
        assertEquals(FailureReason.TIMEOUT, result.getFailureReason());
        assertEquals("timeout", result.getDetails());
    }

    @Test
    @DisplayName("markErrorFailure: sets FAILED, ERROR and details")
    void markErrorFailure_shouldSetFailedErrorAndDetails() {
        // Given
        CheckResult result = new CheckResult();
        result.setStatus(CheckRunStatus.SUCCEEDED);
        result.setFailureReason(null);
        result.setDetails("prev");

        // When
        result.markErrorFailure("error");

        // Then
        assertEquals(CheckRunStatus.FAILED, result.getStatus());
        assertEquals(FailureReason.ERROR, result.getFailureReason());
        assertEquals("error", result.getDetails());
    }

    @Test
    @DisplayName("markHttpStatusMismatchFailure: sets FAILED, HTTP_STATUS_MISMATCH and details")
    void markHttpStatusMismatchFailure_shouldSetFailedHttpStatusMismatchAndDetails() {
        // Given
        CheckResult result = new CheckResult();
        result.setStatus(CheckRunStatus.SUCCEEDED);
        result.setFailureReason(null);
        result.setDetails("prev");

        // When
        result.markHttpStatusMismatchFailure("mismatch");

        // Then
        assertEquals(CheckRunStatus.FAILED, result.getStatus());
        assertEquals(FailureReason.HTTP_STATUS_MISMATCH, result.getFailureReason());
        assertEquals("mismatch", result.getDetails());
    }

    @Test
    @DisplayName("Getters and setters: correctly store and return values")
    void gettersAndSetters_shouldWorkCorrectly() {
        // Given
        CheckResult result = new CheckResult();
        Check check = new Check();
        check.setId(5L);
        LocalDateTime startedAt = LocalDateTime.of(2024, 2, 1, 12, 0);
        LocalDateTime finishedAt = LocalDateTime.of(2024, 2, 1, 12, 10);

        // When
        result.setId(2L);
        result.setCheck(check);
        result.setStartedAt(startedAt);
        result.setFinishedAt(finishedAt);
        result.setStatus(CheckRunStatus.FAILED);
        result.setFailureReason(FailureReason.ERROR);
        result.setDetails("details");

        // Then
        assertEquals(2L, result.id());
        assertSame(check, result.getCheck());
        assertEquals(startedAt, result.getStartedAt());
        assertEquals(finishedAt, result.getFinishedAt());
        assertEquals(CheckRunStatus.FAILED, result.getStatus());
        assertEquals(FailureReason.ERROR, result.getFailureReason());
        assertEquals("details", result.getDetails());
    }

    @Test
    @DisplayName("equals: same instance -> true")
    void equals_shouldReturnTrue_whenSameInstance() {
        // Given
        CheckResult result = new CheckResult();

        // When
        boolean equals = result.equals(result);

        // Then
        assertTrue(equals);
    }

    @Test
    @DisplayName("equals: null -> false")
    void equals_shouldReturnFalse_whenOtherIsNull() {
        // Given
        CheckResult result = new CheckResult();

        // When
        boolean equals = result.equals(null);

        // Then
        assertFalse(equals);
    }

    @Test
    @DisplayName("equals: different class -> false")
    void equals_shouldReturnFalse_whenOtherIsDifferentClass() {
        // Given
        CheckResult result = new CheckResult();
        Object other = new Object();

        // When
        boolean equals = result.equals(other);

        // Then
        assertFalse(equals);
    }

    @Test
    @DisplayName("equals: both without id -> false")
    void equals_shouldReturnFalse_whenBothIdsAreNull() {
        // Given
        CheckResult first = new CheckResult();
        CheckResult second = new CheckResult();

        // When
        boolean equals = first.equals(second);

        // Then
        assertFalse(equals);
    }

    @Test
    @DisplayName("equals: equal ids -> true")
    void equals_shouldReturnTrue_whenIdsAreEqual() {
        // Given
        CheckResult first = new CheckResult();
        first.setId(10L);
        CheckResult second = new CheckResult();
        second.setId(10L);

        // When
        boolean equals = first.equals(second);

        // Then
        assertTrue(equals);
    }

    @Test
    @DisplayName("equals: different ids -> false")
    void equals_shouldReturnFalse_whenIdsAreDifferent() {
        // Given
        CheckResult first = new CheckResult();
        first.setId(10L);
        CheckResult second = new CheckResult();
        second.setId(20L);

        // When
        boolean equals = first.equals(second);

        // Then
        assertFalse(equals);
    }

    @Test
    @DisplayName("hashCode: based on the actual Hibernate class")
    void hashCode_shouldBeBasedOnHibernateClass() {
        // Given
        CheckResult result = new CheckResult();

        // When
        int hash = result.hashCode();

        // Then
        assertEquals(CheckResult.class.hashCode(), hash);
    }

    @Test
    @DisplayName("toString: contains all main fields and checkId")
    void toString_shouldContainAllMainFieldsAndCheckId() {
        // Given
        CheckResult result = new CheckResult();
        result.setId(1L);

        Check check = new Check();
        check.setId(3L);
        result.setCheck(check);

        LocalDateTime startedAt = LocalDateTime.of(2024, 3, 1, 8, 0);
        LocalDateTime finishedAt = LocalDateTime.of(2024, 3, 1, 8, 5);
        result.setStartedAt(startedAt);
        result.setFinishedAt(finishedAt);
        result.setStatus(CheckRunStatus.FAILED);
        result.setFailureReason(FailureReason.ERROR);
        result.setDetails("some details");

        // When
        String str = result.toString();

        // Then
        assertNotNull(str);
        assertTrue(str.startsWith("CheckResult{"));
        assertTrue(str.contains("id=1"));
        assertTrue(str.contains("checkId=3"));
        assertTrue(str.contains("startedAt=" + startedAt));
        assertTrue(str.contains("finishedAt=" + finishedAt));
        assertTrue(str.contains("status=FAILED"));
        assertTrue(str.contains("failureReason=ERROR"));
        assertTrue(str.contains("details='some details'"));
    }

    @Test
    @DisplayName("toString: correctly handles null check and null details")
    void toString_shouldHandleNullCheckAndDetails() {
        // Given
        CheckResult result = new CheckResult();
        result.setId(2L);
        result.setStartedAt(LocalDateTime.of(2024, 4, 1, 9, 0));
        result.setStatus(CheckRunStatus.SUCCEEDED);
        result.setDetails(null);

        // When
        String str = result.toString();

        // Then
        assertNotNull(str);
        assertTrue(str.contains("id=2"));
        assertTrue(str.contains("checkId=null"));
        assertTrue(str.contains("status=SUCCEEDED"));
        assertTrue(str.contains("failureReason=null"));
        assertTrue(str.contains("details='null'"));
    }
}
