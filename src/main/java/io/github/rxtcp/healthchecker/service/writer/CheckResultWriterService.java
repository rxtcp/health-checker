package io.github.rxtcp.healthchecker.service.writer;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.repository.CheckResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static io.github.rxtcp.healthchecker.domain.CheckRunStatus.PROCESSING;
import static org.springframework.transaction.annotation.Isolation.READ_COMMITTED;

/**
 * Service responsible for recording the start and completion of check executions.
 */
@Service
public class CheckResultWriterService implements CheckResultWriter {

    /**
     * Repository used to persist {@link CheckResult} entities.
     */
    private final CheckResultRepository checkResultRepository;

    /**
     * Creates a new {@link CheckResultWriterService} with the given repository.
     *
     * @param checkResultRepository repository for persisting check results
     */
    @Autowired
    public CheckResultWriterService(CheckResultRepository checkResultRepository) {
        this.checkResultRepository = checkResultRepository;
    }

    /**
     * Creates a new {@link CheckResult} representing the start of processing.
     *
     * <p>Sets:</p>
     * <ul>
     *   <li>{@code check} to the given {@link Check};</li>
     *   <li>{@code startedAt} to {@link LocalDateTime#now()};</li>
     *   <li>{@code status} to {@link io.github.rxtcp.healthchecker.domain.CheckRunStatus#PROCESSING}.</li>
     * </ul>
     *
     * @param check check for which the execution is started
     * @return the persisted {@link CheckResult} instance
     */
    @Transactional(isolation = READ_COMMITTED)
    @Override
    public CheckResult recordProcessStart(Check check) {
        var checkResult = CheckResult.builder()
                .check(check)
                .startedAt(LocalDateTime.now())
                .status(PROCESSING)
                .build();
        return checkResultRepository.save(checkResult);
    }

    /**
     * Records the completion of processing for the given {@link CheckResult}.
     *
     * <p>Updates {@code finishedAt} to {@link LocalDateTime#now()} and persists the
     * modified instance. Status, failure reason and details are assumed to have
     * been set prior to calling this method.</p>
     *
     * @param checkResult result of the executed check for which completion should be recorded
     * @return the persisted {@link CheckResult} instance
     */
    @Transactional(isolation = READ_COMMITTED)
    @Override
    public CheckResult recordProcessEnd(CheckResult checkResult) {
        checkResult.setFinishedAt(LocalDateTime.now());
        return checkResultRepository.save(checkResult);
    }
}
