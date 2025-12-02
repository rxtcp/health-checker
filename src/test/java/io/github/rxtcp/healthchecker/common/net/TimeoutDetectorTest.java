package io.github.rxtcp.healthchecker.common.net;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeoutDetectorTest {

    @Test
    @DisplayName("Utility class constructor is accessible via reflection (for coverage)")
    void constructor_shouldBeCallableViaReflection() throws Exception {
        // Given
        Constructor<TimeoutDetector> constructor = TimeoutDetector.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        // When
        TimeoutDetector instance = constructor.newInstance();

        // Then
        assertNotNull(instance);
    }

    @Test
    @DisplayName("null is not a timeout")
    void isTimeout_shouldReturnFalse_whenThrowableIsNull() {
        // Given
        Throwable throwable = null;

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("SocketTimeoutException is always considered a timeout")
    void isTimeout_shouldReturnTrue_forSocketTimeoutException() {
        // Given
        Throwable throwable = new SocketTimeoutException("Read timed out");

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("HttpTimeoutException is always considered a timeout")
    void isTimeout_shouldReturnTrue_forHttpTimeoutException() {
        // Given
        Throwable throwable = new HttpTimeoutException("Request timed out");

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("ConnectException with a message containing 'timed out' (case-insensitive) is considered a timeout")
    void isTimeout_shouldReturnTrue_forConnectExceptionWithTimeoutPhrase() {
        // Given
        Throwable throwable = new ConnectException("Connection TIMED OUT while connecting");

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("ConnectException without the 'timed out' phrase is not considered a timeout")
    void isTimeout_shouldReturnFalse_forConnectExceptionWithoutTimeoutPhrase() {
        // Given
        Throwable throwable = new ConnectException("Connection refused");

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("IOException with the 'timed out' phrase is considered a timeout")
    void isTimeout_shouldReturnTrue_forIOExceptionWithTimeoutPhrase() {
        // Given
        Throwable throwable = new IOException("Operation timed out during IO");

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("IOException without the 'timed out' phrase is not considered a timeout")
    void isTimeout_shouldReturnFalse_forIOExceptionWithoutTimeoutPhrase() {
        // Given
        Throwable throwable = new IOException("Broken pipe");

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("IOException with a null message is not considered a timeout")
    void isTimeout_shouldReturnFalse_forIOExceptionWithNullMessage() {
        // Given
        Throwable throwable = new IOException((String) null);

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("An arbitrary unchecked exception is not considered a timeout")
    void isTimeout_shouldReturnFalse_forNonTimeoutThrowable() {
        // Given
        Throwable throwable = new RuntimeException("Some error");

        // When
        boolean result = TimeoutDetector.isTimeout(throwable);

        // Then
        assertFalse(result);
    }
}
