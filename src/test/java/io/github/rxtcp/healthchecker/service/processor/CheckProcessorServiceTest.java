package io.github.rxtcp.healthchecker.service.processor;

import io.github.rxtcp.healthchecker.domain.CheckType;
import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.service.processor.strategy.CheckStrategy;
import io.github.rxtcp.healthchecker.service.processor.strategy.CheckStrategyFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckProcessorServiceTest {

    @Mock
    private CheckStrategyFactory strategyFactory;

    @Mock
    private CheckStrategy strategy;

    @InjectMocks
    private CheckProcessorService service;

    @Test
    @DisplayName("process: obtains strategy by check type and delegates execution to it")
    void process_shouldDelegateToStrategyReturnedByFactory() {
        // Given
        Check check = new Check();
        check.setType(CheckType.REST_API);
        CheckResult checkResult = new CheckResult();

        when(strategyFactory.getStrategy(CheckType.REST_API)).thenReturn(strategy);

        // When
        service.process(check, checkResult);

        // Then
        verify(strategyFactory).getStrategy(CheckType.REST_API);
        verify(strategy).execute(check, checkResult);
        verifyNoMoreInteractions(strategyFactory, strategy);
    }
}
