package io.github.rxtcp.healthchecker.service.processor.strategy;

import io.github.rxtcp.healthchecker.domain.CheckType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckStrategyFactoryTest {

    @Mock
    private CheckStrategy strategy1;

    @Mock
    private CheckStrategy strategy2;

    @Test
    @DisplayName("getStrategy: returns strategy by type and null for unknown or null type")
    void getStrategy_shouldReturnStrategyByTypeOrNull() {
        // Given
        when(strategy1.getType()).thenReturn(CheckType.REST_API);
        CheckStrategyFactory factory = new CheckStrategyFactory(List.of(strategy1));

        // When
        CheckStrategy found = factory.getStrategy(CheckType.REST_API);
        CheckStrategy notFound = factory.getStrategy(null);

        // Then
        assertSame(strategy1, found);
        assertNull(notFound);
        verify(strategy1).getType();
        verifyNoMoreInteractions(strategy1, strategy2);
    }

    @Test
    @DisplayName("Constructor: duplicate strategy types result in IllegalStateException (Collectors.toMap)")
    void constructor_shouldThrowIllegalStateException_whenDuplicateStrategyTypes() {
        // Given
        when(strategy1.getType()).thenReturn(CheckType.REST_API);
        when(strategy2.getType()).thenReturn(CheckType.REST_API);

        // When
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new CheckStrategyFactory(List.of(strategy1, strategy2))
        );

        // Then
        assertNotNull(exception);
        verify(strategy1).getType();
        verify(strategy2).getType();
        verifyNoMoreInteractions(strategy1, strategy2);
    }
}
