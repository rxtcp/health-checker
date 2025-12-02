package io.github.rxtcp.healthchecker.service.processor.strategy;

import io.github.rxtcp.healthchecker.domain.CheckType;
import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;

/**
 * Strategy interface for executing a health check for a specific {@link CheckType}.
 */
public interface CheckStrategy {

    /**
     * Returns the check type supported by this strategy.
     *
     * @return supported {@link CheckType}
     */
    CheckType getType();

    /**
     * Executes the check.
     *
     * @param check       input data and configuration for the check
     * @param checkResult result object to be populated with the outcome
     */
    void execute(Check check, CheckResult checkResult);
}
