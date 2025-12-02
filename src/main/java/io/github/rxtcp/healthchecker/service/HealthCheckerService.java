package io.github.rxtcp.healthchecker.service;

import io.github.rxtcp.healthchecker.configuration.properties.HealthCheckJobProps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;

/**
 * Service that launches the Spring Batch job responsible for integration health checks.
 *
 * <p>Builds idempotent {@link JobParameters} with a time window and starts the job asynchronously.
 * The {@code windowStart} parameter is used as an identifying parameter, preventing
 * a given time window from being executed more than once.</p>
 */
@Service
public class HealthCheckerService implements HealthChecker {

    /**
     * Name of the identifying job parameter that holds the window start
     * (UTC, milliseconds since epoch).
     */
    public static final String PARAM_WINDOW_START = "windowStart";

    private static final Logger LOGGER = LoggerFactory.getLogger(HealthCheckerService.class);

    /**
     * Asynchronous job launcher used to start the health-check job.
     */
    private final JobLauncher asyncJobLauncher;

    /**
     * Spring Batch job that performs integration health checks.
     */
    private final Job healthCheckJob;

    /**
     * Configuration properties for the health-check job, including window duration.
     */
    private final HealthCheckJobProps jobProps;

    /**
     * Creates a new {@link HealthCheckerService} that delegates job execution to the given
     * {@link JobLauncher} and {@link Job}, using {@link HealthCheckJobProps} for configuration.
     *
     * @param asyncJobLauncher asynchronous launcher for batch jobs
     * @param healthCheckJob   job that executes integration health checks
     * @param jobProps         configuration properties for the health-check job
     */
    @Autowired
    public HealthCheckerService(JobLauncher asyncJobLauncher,
                                Job healthCheckJob,
                                HealthCheckJobProps jobProps) {
        this.asyncJobLauncher = asyncJobLauncher;
        this.healthCheckJob = healthCheckJob;
        this.jobProps = jobProps;
    }

    /**
     * Computes the start of the current time window in milliseconds since the epoch,
     * aligned to a boundary that is a multiple of {@code windowDuration}.
     *
     * <p>Example: with a window of 60 seconds and a current time of 12:03:47,
     * the result is 12:03:00.</p>
     *
     * @param clock          time source (typically {@link Clock#systemUTC()})
     * @param windowDuration window duration; must be greater than {@code 0}
     * @return window start instant in UTC, expressed in milliseconds since epoch
     */
    private static long computeWindowStartEpochMillis(Clock clock, Duration windowDuration) {
        long windowMillis = windowDuration.toMillis();
        long nowMillis = clock.millis();
        return Math.floorDiv(nowMillis, windowMillis) * windowMillis;
    }

    /**
     * Triggers the health-check job using the computed window parameters.
     *
     * <p>The method is safe for repeated invocations: if a parallel execution is already
     * running or the window has already been processed, it logs a message and returns
     * without propagating exceptions to the caller.</p>
     */
    @Override
    public void checkHealth() {
        var jobParameters = buildJobParameters();
        try {
            asyncJobLauncher.run(healthCheckJob, jobParameters);
            LOGGER.info("Integration checks started.");
        } catch (JobExecutionAlreadyRunningException e) {
            LOGGER.info("A parallel instance has already started the integration checks.", e);
        } catch (JobInstanceAlreadyCompleteException | JobRestartException e) {
            LOGGER.info("Integration checks have already been executed.", e);
        } catch (JobParametersInvalidException e) {
            LOGGER.error("Invalid JobParameters: {}", jobParameters, e);
        }
    }


    /**
     * Builds job parameters including the identifying parameter {@link #PARAM_WINDOW_START}.
     *
     * <p>The value is computed as the start of the current time window, aligned to a boundary
     * that is a multiple of {@code windowSeconds} from {@link HealthCheckJobProps#schedule()}.</p>
     *
     * @return {@link JobParameters} to be used for launching the health-check job
     */
    private JobParameters buildJobParameters() {
        var windowStart = computeWindowStartEpochMillis(
                Clock.systemUTC(),
                Duration.ofSeconds(jobProps.schedule().windowSeconds())
        );
        return new JobParametersBuilder()
                .addLong(PARAM_WINDOW_START, windowStart, true)
                .toJobParameters();
    }
}
