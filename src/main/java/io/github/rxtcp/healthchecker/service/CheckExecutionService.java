package io.github.rxtcp.healthchecker.service;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.service.processor.CheckProcessor;
import io.github.rxtcp.healthchecker.service.reader.CheckReader;
import io.github.rxtcp.healthchecker.service.writer.CheckResultWriter;
import io.github.rxtcp.healthchecker.service.writer.CheckWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orchestrates the execution of a single check:
 * reading, processing, persisting the result, and updating the schedule.
 */
@Service
public class CheckExecutionService implements CheckExecution {

    private static final Logger LOGGER = LoggerFactory.getLogger(CheckExecutionService.class);

    /**
     * Service used to read checks together with their profiles.
     */
    private final CheckReader checkReader;

    /**
     * Processor that performs the actual check logic and populates {@link CheckResult}.
     */
    private final CheckProcessor checkProcessor;

    /**
     * Writer responsible for updating the check schedule and next execution time.
     */
    private final CheckWriter checkWriter;

    /**
     * Writer responsible for persisting check execution results.
     */
    private final CheckResultWriter checkResultWriter;

    /**
     * Creates a new {@link CheckExecutionService} with all required collaborators.
     *
     * @param checkReader       service used to read checks with profiles
     * @param checkWriter       service used to update check scheduling information
     * @param checkResultWriter service used to persist check results
     * @param checkProcessor    processor that runs the check itself
     */
    @Autowired
    public CheckExecutionService(CheckReader checkReader,
                                 CheckWriter checkWriter,
                                 CheckResultWriter checkResultWriter,
                                 CheckProcessor checkProcessor) {
        this.checkReader = checkReader;
        this.checkWriter = checkWriter;
        this.checkResultWriter = checkResultWriter;
        this.checkProcessor = checkProcessor;
    }

    /**
     * Executes a check by its identifier.
     *
     * <p>Runs outside of any transaction ({@link Propagation#NOT_SUPPORTED});
     * internal operations are transactional in their respective services.</p>
     *
     * <p>Any unexpected top-level exception is logged and swallowed so that the
     * caller is not affected by failures during a single check execution.</p>
     *
     * @param checkId identifier of the check to execute
     */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void execute(long checkId) {
        try {
            var check = checkReader.findWithProfileById(checkId);
            var checkResult = recordStart(check);
            processCheckSafely(check, checkResult);
            finalizeCheckExecution(check, checkResult);
        } catch (Exception exception) {
            LOGGER.error("Check id={}. ERROR: {}", checkId, exception.getMessage(), exception);
        }
    }

    /**
     * Records the start of the check execution and logs the initial state.
     *
     * @param check check being executed
     * @return persisted {@link CheckResult} representing the started execution
     */
    private CheckResult recordStart(Check check) {
        var startedCheckResult = checkResultWriter.recordProcessStart(check);
        LOGGER.info("Check id={}. START: {}, {}", check.id(), check, startedCheckResult);
        return startedCheckResult;
    }

    /**
     * Wraps the core processing logic, catching any exception and marking
     * the result as {@code FAILED/ERROR} when an error occurs.
     *
     * @param check       check to process
     * @param checkResult result object to populate and update
     */
    private void processCheckSafely(Check check, CheckResult checkResult) {
        try {
            checkProcessor.process(check, checkResult);
        } catch (Exception exception) {
            LOGGER.error("Check id={}. ERROR: {}, message={}",
                    check.id(), check, exception.getMessage(), exception);
            checkResult.markErrorFailure(exception.getMessage());
        }
    }

    /**
     * Finalizes the check execution: records the end of processing,
     * updates the next execution time, and logs the final state.
     *
     * @param check       executed check
     * @param checkResult final result of the execution
     */
    private void finalizeCheckExecution(Check check, CheckResult checkResult) {
        checkResultWriter.recordProcessEnd(checkResult);
        checkWriter.updateNextExecutionTime(check, checkResult);
        LOGGER.info("Check id={}. END: {}, {}", check.id(), check, checkResult);
    }
}
