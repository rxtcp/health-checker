package io.github.rxtcp.healthchecker.service.writer;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;

/**
 * Writer for persisting changes to {@link Check} entities.
 */
public interface CheckWriter {

    /**
     * Updates the next execution time of the given {@link Check} based on the current run result.
     *
     * <p>Typical implementations derive the new {@code nextRunAt} value from the
     * {@link CheckResult} (for example, using {@code finishedAt + runIntervalMin})
     * and then persist the updated {@link Check}.</p>
     *
     * @param check       check whose schedule should be updated
     * @param checkResult result of the current execution
     * @return the updated {@link Check} instance
     */
    Check updateNextExecutionTime(Check check, CheckResult checkResult);
}
