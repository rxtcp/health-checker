package io.github.rxtcp.healthchecker.service;

import io.github.rxtcp.healthchecker.configuration.properties.HealthCheckJobProps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameter;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;

import java.util.Map;

import static io.github.rxtcp.healthchecker.service.HealthCheckerService.PARAM_WINDOW_START;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthCheckerServiceTest {

    @Mock
    private JobLauncher asyncJobLauncher;

    @Mock
    private Job healthCheckJob;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private HealthCheckJobProps jobProps;

    @InjectMocks
    private HealthCheckerService service;

    @Test
    @DisplayName("checkHealth: successfully starts the job with windowStart parameter")
    void checkHealth_shouldRunJobWithWindowStartParameter() throws Exception {
        // Given
        when(jobProps.schedule().windowSeconds()).thenReturn(60); // 60-second window
        when(asyncJobLauncher.run(eq(healthCheckJob), any(JobParameters.class)))
                .thenReturn(mock(JobExecution.class));

        // When
        service.checkHealth();

        // Then
        var jobParamsCaptor = org.mockito.ArgumentCaptor.forClass(JobParameters.class);
        verify(asyncJobLauncher).run(eq(healthCheckJob), jobParamsCaptor.capture());

        JobParameters captured = jobParamsCaptor.getValue();
        assertNotNull(captured);

        Map<String, JobParameter<?>> parameters = captured.getParameters();
        assertTrue(parameters.containsKey(PARAM_WINDOW_START));

        JobParameter<?> windowStartParam = parameters.get(PARAM_WINDOW_START);
        assertNotNull(windowStartParam);
        assertTrue(windowStartParam.isIdentifying());
        assertNotNull(windowStartParam.getValue());
    }

    @Test
    @DisplayName("checkHealth: JobExecutionAlreadyRunningException is swallowed, method completes without exception")
    void checkHealth_shouldSwallowJobExecutionAlreadyRunningException() throws Exception {
        // Given
        when(jobProps.schedule().windowSeconds()).thenReturn(60);
        doThrow(new JobExecutionAlreadyRunningException("already running"))
                .when(asyncJobLauncher)
                .run(eq(healthCheckJob), any(JobParameters.class));

        // When
        service.checkHealth();

        // Then
        verify(asyncJobLauncher).run(eq(healthCheckJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("checkHealth: JobInstanceAlreadyCompleteException is swallowed, method completes without exception")
    void checkHealth_shouldSwallowJobInstanceAlreadyCompleteException() throws Exception {
        // Given
        when(jobProps.schedule().windowSeconds()).thenReturn(60);
        doThrow(new JobInstanceAlreadyCompleteException("already complete"))
                .when(asyncJobLauncher)
                .run(eq(healthCheckJob), any(JobParameters.class));

        // When
        service.checkHealth();

        // Then
        verify(asyncJobLauncher).run(eq(healthCheckJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("checkHealth: JobRestartException is swallowed, method completes without exception")
    void checkHealth_shouldSwallowJobRestartException() throws Exception {
        // Given
        when(jobProps.schedule().windowSeconds()).thenReturn(60);
        doThrow(new JobRestartException("restart error"))
                .when(asyncJobLauncher)
                .run(eq(healthCheckJob), any(JobParameters.class));

        // When
        service.checkHealth();

        // Then
        verify(asyncJobLauncher).run(eq(healthCheckJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("checkHealth: JobParametersInvalidException is swallowed, method completes without exception")
    void checkHealth_shouldSwallowJobParametersInvalidException() throws Exception {
        // Given
        when(jobProps.schedule().windowSeconds()).thenReturn(60);
        doThrow(new JobParametersInvalidException("invalid params"))
                .when(asyncJobLauncher)
                .run(eq(healthCheckJob), any(JobParameters.class));

        // When
        service.checkHealth();

        // Then
        verify(asyncJobLauncher).run(eq(healthCheckJob), any(JobParameters.class));
    }
}
