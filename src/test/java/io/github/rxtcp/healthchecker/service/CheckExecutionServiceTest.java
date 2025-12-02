package io.github.rxtcp.healthchecker.service;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.service.processor.CheckProcessor;
import io.github.rxtcp.healthchecker.service.reader.CheckReader;
import io.github.rxtcp.healthchecker.service.writer.CheckResultWriter;
import io.github.rxtcp.healthchecker.service.writer.CheckWriter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckExecutionServiceTest {

    @Mock
    private CheckReader checkReader;

    @Mock
    private CheckProcessor checkProcessor;

    @Mock
    private CheckWriter checkWriter;

    @Mock
    private CheckResultWriter checkResultWriter;

    @InjectMocks
    private CheckExecutionService service;

    @Test
    @DisplayName("execute: happy path — reads check, records start, processes and finishes")
    void execute_shouldRunCheckAndPersistResultOnSuccess() {
        // Given
        long checkId = 42L;
        Check check = new Check();
        check.setId(checkId);
        CheckResult checkResult = new CheckResult();

        when(checkReader.findWithProfileById(checkId)).thenReturn(check);
        when(checkResultWriter.recordProcessStart(check)).thenReturn(checkResult);
        // checkProcessor.process is a no-op by default (successful scenario)

        // When
        service.execute(checkId);

        // Then
        verify(checkReader).findWithProfileById(checkId);
        verify(checkResultWriter).recordProcessStart(check);
        verify(checkProcessor).process(check, checkResult);
        verify(checkResultWriter).recordProcessEnd(checkResult);
        verify(checkWriter).updateNextExecutionTime(check, checkResult);
        verifyNoMoreInteractions(checkReader, checkProcessor, checkWriter, checkResultWriter);
    }

    @Test
    @DisplayName("execute: when processor throws, marks result as ERROR and still finalizes")
    void execute_shouldMarkErrorFailureAndFinalizeWhenProcessorThrows() {
        // Given
        long checkId = 100L;
        Check check = new Check();
        check.setId(checkId);
        CheckResult checkResult = mock(CheckResult.class);

        when(checkReader.findWithProfileById(checkId)).thenReturn(check);
        when(checkResultWriter.recordProcessStart(check)).thenReturn(checkResult);

        RuntimeException processingException = new RuntimeException("boom");
        doThrow(processingException).when(checkProcessor).process(check, checkResult);

        // When
        service.execute(checkId);

        // Then
        verify(checkReader).findWithProfileById(checkId);
        verify(checkResultWriter).recordProcessStart(check);
        verify(checkProcessor).process(check, checkResult);
        verify(checkResult).markErrorFailure(processingException.getMessage());
        verify(checkResultWriter).recordProcessEnd(checkResult);
        verify(checkWriter).updateNextExecutionTime(check, checkResult);
    }

    @Test
    @DisplayName("execute: any top-level exception is logged and swallowed (outer try/catch)")
    void execute_shouldSwallowTopLevelException() {
        // Given
        long checkId = 7L;
        RuntimeException exception = new RuntimeException("read failed");
        when(checkReader.findWithProfileById(checkId)).thenThrow(exception);

        // When
        service.execute(checkId);

        // Then
        verify(checkReader).findWithProfileById(checkId);
        verifyNoMoreInteractions(checkReader, checkProcessor, checkWriter, checkResultWriter);
    }
}
