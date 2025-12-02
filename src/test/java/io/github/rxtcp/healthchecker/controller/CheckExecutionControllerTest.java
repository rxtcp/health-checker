package io.github.rxtcp.healthchecker.controller;

import io.github.rxtcp.healthchecker.service.CheckExecution;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class CheckExecutionControllerTest {

    @Mock
    private CheckExecution checkExecution;

    @InjectMocks
    private CheckExecutionController controller;

    @Test
    @DisplayName("execute: calls the service and returns 204 No Content")
    void execute_shouldCallServiceAndReturnNoContent() {
        // Given
        Long id = 42L;

        // When
        ResponseEntity<Void> response = controller.execute(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(checkExecution).execute(id);
        verifyNoMoreInteractions(checkExecution);
    }
}
