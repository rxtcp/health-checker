package io.github.rxtcp.healthchecker;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

class HealthCheckerApplicationTest {

    @Test
    @DisplayName("main: delegates startup to SpringApplication.run and does not throw exceptions")
    void main_shouldDelegateToSpringApplicationRun() {
        // Given
        String[] args = {"--spring.profiles.active=test"};
        try (MockedStatic<SpringApplication> springApp = mockStatic(SpringApplication.class)) {
            springApp.when(() -> SpringApplication.run(HealthCheckerApplication.class, args))
                    .thenReturn(mock(ConfigurableApplicationContext.class));

            // When
            assertDoesNotThrow(() -> HealthCheckerApplication.main(args));

            // Then
            springApp.verify(() -> SpringApplication.run(HealthCheckerApplication.class, args));
        }
    }
}
