package io.github.rxtcp.healthchecker.service.reader;

import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.repository.CheckRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckReaderServiceTest {

    @Mock
    private CheckRepository checkRepository;

    @InjectMocks
    private CheckReaderService service;

    @Test
    @DisplayName("findDueIds: simply delegates the call to the repository")
    void findDueIds_shouldDelegateToRepository() {
        // Given
        List<Long> ids = List.of(1L, 2L, 3L);
        when(checkRepository.findDueCheckIdsNow()).thenReturn(ids);

        // When
        List<Long> result = service.findDueIds();

        // Then
        assertSame(ids, result);
        verify(checkRepository).findDueCheckIdsNow();
        verifyNoMoreInteractions(checkRepository);
    }

    @Test
    @DisplayName("findWithProfileById: finds the entity and returns it")
    void findWithProfileById_shouldReturnEntityWhenFound() {
        // Given
        long id = 42L;
        Check check = new Check();
        check.setId(id);
        when(checkRepository.findWithProfileById(id)).thenReturn(Optional.of(check));

        // When
        Check result = service.findWithProfileById(id);

        // Then
        assertSame(check, result);
        verify(checkRepository).findWithProfileById(id);
        verifyNoMoreInteractions(checkRepository);
    }

    @Test
    @DisplayName("findWithProfileById: when no record is found, throws EntityNotFoundException with id in the message")
    void findWithProfileById_shouldThrowEntityNotFoundExceptionWhenNotFound() {
        // Given
        long id = 99L;
        when(checkRepository.findWithProfileById(id)).thenReturn(Optional.empty());

        // When
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> service.findWithProfileById(id)
        );

        // Then
        assertTrue(exception.getMessage().contains("Check"));
        assertTrue(exception.getMessage().contains("id=" + id));
        verify(checkRepository).findWithProfileById(id);
        verifyNoMoreInteractions(checkRepository);
    }
}
