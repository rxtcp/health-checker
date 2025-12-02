package io.github.rxtcp.healthchecker.service.processor;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.service.processor.strategy.CheckStrategyFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED;

/**
 * Delegates check execution to a strategy selected by check type.
 *
 * <p>Executed without a transactional context (NOT_SUPPORTED).</p>
 */
@Service
public class CheckProcessorService implements CheckProcessor {

    /**
     * Registry/factory of strategies used to process checks by type.
     */
    private final CheckStrategyFactory strategyFactory;

    @Autowired
    public CheckProcessorService(CheckStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    /**
     * Executes the check using a strategy resolved from the check type.
     *
     * @param check       input data for the check
     * @param checkResult mutable result holder to be populated by the strategy
     */
    @Transactional(propagation = NOT_SUPPORTED)
    @Override
    public void process(Check check, CheckResult checkResult) {
        strategyFactory.getStrategy(check.getType())
                .execute(check, checkResult);
    }
}
