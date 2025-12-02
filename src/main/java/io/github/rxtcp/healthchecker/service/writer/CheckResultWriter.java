package io.github.rxtcp.healthchecker.service.writer;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;

/**
 * Component responsible for persisting the progress and outcome of a check execution.
 */
public interface CheckResultWriter {

    /**
     * Records the start of processing for the given {@link Check}.
     *
     * <p>Typical implementations create a new {@link CheckResult} instance,
     * associate it with the supplied check, set the start timestamp and an
     * appropriate "in progress" status, and then persist it.</p>
     *
     * @param check check for which processing is being started
     * @return newly created and persisted {@link CheckResult} instance
     */
    CheckResult recordProcessStart(Check check);

    /**
     * Records the completion of processing for the given {@link CheckResult}.
     *
     * <p>Typical implementations update the completion timestamp and persist
     * the updated result. Status, failure reason and details are usually
     * assumed to be set prior to calling this method.</p>
     *
     * @param checkResult result of the executed check whose completion must be recorded
     * @return updated and persisted {@link CheckResult} instance
     */
    CheckResult recordProcessEnd(CheckResult checkResult);
}
