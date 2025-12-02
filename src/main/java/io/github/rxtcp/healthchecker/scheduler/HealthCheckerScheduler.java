package io.github.rxtcp.healthchecker.scheduler;

import io.github.rxtcp.healthchecker.service.HealthChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Scheduler for periodic health checks of external integrations.
 *
 * <p>Enabled only when
 * {@code health-checker.batch.jobs.health-check-job.schedule.enabled=true}.</p>
 *
 * <p>Cron expression and time zone are taken from:</p>
 * <ul>
 *   <li>{@code health-checker.batch.jobs.health-check-job.schedule.cron}</li>
 *   <li>{@code health-checker.batch.jobs.health-check-job.schedule.time-zone}</li>
 * </ul>
 *
 * @see HealthChecker
 */
@Service
@ConditionalOnProperty(
        value = "health-checker.batch.jobs.health-check-job.schedule.enabled",
        havingValue = "true"
)
public class HealthCheckerScheduler {

    /**
     * Service that performs the actual health checks for external integrations.
     */
    private final HealthChecker healthChecker;

    /**
     * Creates a new scheduler instance that delegates to the given {@link HealthChecker}.
     *
     * @param healthChecker service responsible for performing health checks
     */
    @Autowired
    public HealthCheckerScheduler(HealthChecker healthChecker) {
        this.healthChecker = healthChecker;
    }

    /**
     * Scheduler entry point.
     *
     * <p>Executed according to the cron schedule configured in the application
     * properties and triggers health checks for all supported integrations.</p>
     *
     * <p>The method is intended to be idempotent and fast so that the scheduler
     * thread is not blocked.</p>
     */
    @Scheduled(
            cron = "${health-checker.batch.jobs.health-check-job.schedule.cron}",
            zone = "${health-checker.batch.jobs.health-check-job.schedule.time-zone}"
    )
    public void tick() {
        healthChecker.checkHealth();
    }
}
