package io.github.rxtcp.healthchecker.service.processor;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;

/**
 * Processor responsible for executing a single check.
 *
 * <p>Defines a common entry point for check execution. Implementations
 * may delegate to specific strategies, perform orchestration, or apply
 * additional cross-cutting concerns (logging, metrics, etc.).</p>
 */
public interface CheckProcessor {

    /**
     * Executes a check.
     *
     * @param check       input data and configuration for the check
     * @param checkResult mutable result object to be populated with the outcome
     */
    void process(Check check, CheckResult checkResult);
}
