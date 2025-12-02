package io.github.rxtcp.healthchecker.service.writer;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.repository.CheckRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckWriterServiceTest {

    @Mock
    private CheckRepository checkRepository;

    @Mock
    private CheckResult checkResult;

    @InjectMocks
    private CheckWriterService service;

    @Test
    @DisplayName("updateNextExecutionTime: sets nextRunAt and saves Check")
    void updateNextExecutionTime_shouldSetNextRunAtAndSaveCheck() {
        // Given
        Check check = new Check();
        check.setRunIntervalMin(15);
        LocalDateTime finishedAt = LocalDateTime.of(2024, 1, 1, 10, 0);

        when(checkResult.getFinishedAt()).thenReturn(finishedAt);
        when(checkRepository.save(check)).thenReturn(check);

        // When
        Check result = service.updateNextExecutionTime(check, checkResult);

        // Then
        assertSame(check, result);
        assertEquals(finishedAt.plusMinutes(15), check.getNextRunAt());
        verify(checkResult).getFinishedAt();
        verify(checkRepository).save(check);
        verifyNoMoreInteractions(checkResult, checkRepository);
    }
}
