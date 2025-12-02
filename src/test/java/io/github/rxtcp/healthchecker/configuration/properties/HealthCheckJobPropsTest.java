package io.github.rxtcp.healthchecker.configuration.properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HealthCheckJobPropsTest {

    @Test
    @DisplayName("HealthCheckJobProps and nested records correctly store and return values")
    void records_shouldStoreAndReturnGivenValues() {
        // Given
        HealthCheckJobProps.WorkerStepProps workerStep =
                new HealthCheckJobProps.WorkerStepProps(true, "hc-worker-", 8);

        HealthCheckJobProps.ScheduleProps schedule =
                new HealthCheckJobProps.ScheduleProps(true, "0 * * * * *", "UTC", 60);

        // When
        HealthCheckJobProps props = new HealthCheckJobProps(workerStep, schedule);

        // Then
        assertSame(workerStep, props.workerStep());
        assertSame(schedule, props.schedule());

        assertTrue(props.workerStep().virtualThreadsEnabled());
        assertEquals("hc-worker-", props.workerStep().threadNamePrefix());
        assertEquals(8, props.workerStep().concurrencyLimit());

        assertTrue(props.schedule().enabled());
        assertEquals("0 * * * * *", props.schedule().cron());
        assertEquals("UTC", props.schedule().timeZone());
        assertEquals(60, props.schedule().windowSeconds());
    }
}
