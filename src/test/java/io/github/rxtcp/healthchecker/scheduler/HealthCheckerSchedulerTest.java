package io.github.rxtcp.healthchecker.scheduler;

import io.github.rxtcp.healthchecker.service.HealthChecker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class HealthCheckerSchedulerTest {

    @Mock
    private HealthChecker healthChecker;

    @InjectMocks
    private HealthCheckerScheduler scheduler;

    @Test
    @DisplayName("tick: delegates the call to HealthChecker.checkHealth()")
    void tick_shouldDelegateToHealthChecker() {
        // Given

        // When
        scheduler.tick();

        // Then
        verify(healthChecker).checkHealth();
        verifyNoMoreInteractions(healthChecker);
    }
}
