package io.github.rxtcp.healthchecker.service.writer;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.repository.CheckResultRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static io.github.rxtcp.healthchecker.domain.CheckRunStatus.PROCESSING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckResultWriterServiceTest {

    @Mock
    private CheckResultRepository checkResultRepository;

    @InjectMocks
    private CheckResultWriterService service;

    @Test
    @DisplayName("recordProcessStart: creates a CheckResult with status PROCESSING and startedAt and saves it")
    void recordProcessStart_shouldCreateProcessingResultWithStartedAtAndSaveIt() {
        // Given
        Check check = new Check();
        check.setId(1L);

        when(checkResultRepository.save(any(CheckResult.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CheckResult result = service.recordProcessStart(check);

        // Then
        ArgumentCaptor<CheckResult> captor = ArgumentCaptor.forClass(CheckResult.class);
        verify(checkResultRepository).save(captor.capture());

        CheckResult saved = captor.getValue();
        assertSame(saved, result);
        assertSame(check, result.getCheck());
        assertEquals(PROCESSING, result.getStatus());
        assertNotNull(result.getStartedAt());
    }

    @Test
    @DisplayName("recordProcessEnd: updates finishedAt and saves CheckResult")
    void recordProcessEnd_shouldUpdateFinishedAtAndSave() {
        // Given
        CheckResult checkResult = new CheckResult();
        LocalDateTime oldFinishedAt = LocalDateTime.of(2000, 1, 1, 0, 0);
        checkResult.setFinishedAt(oldFinishedAt);

        when(checkResultRepository.save(checkResult)).thenReturn(checkResult);

        // When
        CheckResult result = service.recordProcessEnd(checkResult);

        // Then
        verify(checkResultRepository).save(checkResult);
        assertSame(checkResult, result);
        assertNotNull(checkResult.getFinishedAt());
        assertNotEquals(oldFinishedAt, checkResult.getFinishedAt());
        assertTrue(checkResult.getFinishedAt().isAfter(oldFinishedAt));
    }
}
