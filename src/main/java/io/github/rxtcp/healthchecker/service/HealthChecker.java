package io.github.rxtcp.healthchecker.service;

/**
 * Service responsible for performing health checks of external integrations.
 */
public interface HealthChecker {

    /**
     * Triggers health checks for all configured integrations.
     */
    void checkHealth();
}
