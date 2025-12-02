package io.github.rxtcp.healthchecker.configuration.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for the health-check batch job.
 *
 * <p>Properties are bound to the prefix
 * {@code health-checker.batch.jobs.health-check-job}.</p>
 *
 * <p>Contains configuration for:</p>
 * <ul>
 *   <li>the worker step that performs the health checks</li>
 *   <li>the scheduling of the health-check job</li>
 * </ul>
 */
@Validated
@ConfigurationProperties("health-checker.batch.jobs.health-check-job")
public record HealthCheckJobProps(
        /**
         * Worker step configuration, including threading and concurrency limits.
         */
        WorkerStepProps workerStep,

        /**
         * Schedule configuration for when and how often the job runs.
         */
        ScheduleProps schedule
) {

    /**
     * Configuration properties for the worker step that executes health checks.
     */
    public record WorkerStepProps(
            /**
             * Whether virtual threads are enabled for worker execution.
             */
            boolean virtualThreadsEnabled,

            /**
             * Prefix used for worker thread names.
             * <p>Must not be blank.</p>
             */
            @NotBlank String threadNamePrefix,

            /**
             * Maximum number of health checks executed concurrently.
             * <p>Must be at least {@code 1}.</p>
             */
            @Min(1) int concurrencyLimit
    ) {
    }

    /**
     * Configuration properties for scheduling the health-check job.
     */
    public record ScheduleProps(
            /**
             * Whether the scheduled execution of the job is enabled.
             */
            boolean enabled,

            /**
             * Cron expression that defines the job schedule.
             * <p>Must not be blank.</p>
             */
            @NotBlank String cron,

            /**
             * Time zone identifier used to interpret the cron expression.
             * <p>Must not be blank.</p>
             */
            @NotBlank String timeZone,

            /**
             * Time window, in seconds, used for job execution or aggregation.
             * <p>Must be at least {@code 1}.</p>
             */
            @Min(1) int windowSeconds
    ) {
    }
}
