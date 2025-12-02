package io.github.rxtcp.healthchecker.domain;

/**
 * Execution status of a health check run.
 */
public enum CheckRunStatus {

    /**
     * The check is currently being executed.
     */
    PROCESSING,

    /**
     * The check has completed successfully.
     */
    SUCCEEDED,

    /**
     * The check has completed with an error.
     */
    FAILED
}
