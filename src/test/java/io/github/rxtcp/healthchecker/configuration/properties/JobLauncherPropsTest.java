package io.github.rxtcp.healthchecker.configuration.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobLauncherPropsTest {

    @Test
    @DisplayName("JobLauncherProps correctly stores and returns field values")
    void record_shouldStoreAndReturnGivenValues() {
        // Given
        boolean virtualThreadsEnabled = true;
        String threadNamePrefix = "job-launcher-";
        int concurrencyLimit = 16;

        // When
        JobLauncherProps props = new JobLauncherProps(
                virtualThreadsEnabled,
                threadNamePrefix,
                concurrencyLimit
        );

        // Then
        assertTrue(props.virtualThreadsEnabled());
        assertEquals(threadNamePrefix, props.threadNamePrefix());
        assertEquals(concurrencyLimit, props.concurrencyLimit());
    }
}
