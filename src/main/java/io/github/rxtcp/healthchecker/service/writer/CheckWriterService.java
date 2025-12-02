package io.github.rxtcp.healthchecker.service.writer;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.repository.CheckRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.transaction.annotation.Isolation.READ_COMMITTED;

/**
 * Service responsible for updating the scheduled next execution time of a {@link Check}.
 */
@Service
public class CheckWriterService implements CheckWriter {

    /**
     * Repository used to persist {@link Check} entities.
     */
    private final CheckRepository checkRepository;

    /**
     * Creates a new {@link CheckWriterService} backed by the given {@link CheckRepository}.
     *
     * @param checkRepository repository for persisting checks
     */
    @Autowired
    public CheckWriterService(CheckRepository checkRepository) {
        this.checkRepository = checkRepository;
    }

    /**
     * Updates {@code nextRunAt} based on the result of the current execution and persists the {@link Check}.
     *
     * <p>The next execution time is computed as:</p>
     * <pre>
     * nextRunAt = finishedAt + runIntervalMin
     * </pre>
     *
     * <p>If a {@link CannotAcquireLockException} occurs, the method is automatically retried
     * up to three times with an exponential backoff starting at 200 ms.</p>
     *
     * <p>The update is performed within a transaction with READ_COMMITTED isolation.</p>
     *
     * @param check       the check whose schedule should be updated
     * @param checkResult the result of the current execution (used for {@code finishedAt})
     * @return the updated {@link Check} entity
     */
    @Retryable(
            retryFor = CannotAcquireLockException.class,
            backoff = @Backoff(delay = 200, multiplier = 2)
    )
    @Transactional(isolation = READ_COMMITTED)
    @Override
    public Check updateNextExecutionTime(Check check, CheckResult checkResult) {
        var finishedAt = checkResult.getFinishedAt();
        var nextRunAt = finishedAt.plusMinutes(check.getRunIntervalMin());
        check.setNextRunAt(nextRunAt);
        return checkRepository.save(check);
    }
}
