package io.github.rxtcp.healthchecker.configuration.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for the JobLauncher
 * (prefix: {@code health-checker.batch.job-launcher}).
 *
 * @param virtualThreadsEnabled whether virtual threads should be enabled
 * @param threadNamePrefix      prefix for worker thread names (must not be blank)
 * @param concurrencyLimit      maximum level of parallelism (must be ≥ 1)
 */
@Validated
@ConfigurationProperties("health-checker.batch.job-launcher")
public record JobLauncherProps(
        boolean virtualThreadsEnabled,
        @NotBlank String threadNamePrefix,
        @Min(1) int concurrencyLimit
) {
}
