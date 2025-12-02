package io.github.rxtcp.healthchecker.service;

/**
 * Service responsible for triggering check execution.
 */
public interface CheckExecution {

    /**
     * Executes a check by its identifier.
     *
     * @param checkId unique identifier of the check to execute
     */
    void execute(long checkId);
}
