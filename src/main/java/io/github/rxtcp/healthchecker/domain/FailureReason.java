package io.github.rxtcp.healthchecker.domain;

/**
 * Reason why a health check execution has failed.
 */
public enum FailureReason {

    /**
     * The check failed due to a timeout.
     */
    TIMEOUT,

    /**
     * The check failed due to an execution error.
     */
    ERROR,

    /**
     * The actual HTTP status code does not match the expected one.
     */
    HTTP_STATUS_MISMATCH
}
