package io.github.rxtcp.healthchecker.service.processor.strategy;

import io.github.rxtcp.healthchecker.domain.CheckType;
import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.entity.RestApiProfile;
import io.github.rxtcp.healthchecker.integration.http.RestRequestFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestApiCheckStrategyTest {

    @Mock
    private RestRequestFactory restRequestFactory;

    @Mock
    private RestClient.RequestBodySpec requestBodySpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @Mock
    private CheckResult checkResult;

    @InjectMocks
    private RestApiCheckStrategy strategy;

    @Test
    @DisplayName("getType: returns REST_API")
    void getType_shouldReturnRestApi() {
        // Given

        // When
        CheckType type = strategy.getType();

        // Then
        assertEquals(CheckType.REST_API, type);
    }

    @Test
    @DisplayName("execute: successful scenario — HTTP code matches, marks result as Succeeded")
    void execute_shouldMarkSucceededWhenHttpCodeMatchesExpected() {
        // Given
        Check check = new Check();
        check.setId(1L);
        RestApiProfile profile = new RestApiProfile();
        profile.setExpectedHttpCode(200);
        check.attachProfile(profile, CheckType.REST_API);

        ResponseEntity<String> responseEntity =
                ResponseEntity.status(HttpStatus.OK).body("OK");

        when(restRequestFactory.prepare(profile)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.toEntity(String.class)).thenReturn(responseEntity);

        // When
        strategy.execute(check, checkResult);

        // Then
        verify(restRequestFactory).prepare(profile);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).onStatus(any(), any());
        verify(responseSpec).toEntity(String.class);
        verify(checkResult).markSucceeded("OK");
        verify(checkResult, never()).markHttpStatusMismatchFailure(anyString());
        verify(checkResult, never()).markErrorFailure(anyString());
        verify(checkResult, never()).markTimeoutFailure(anyString());
    }

    @Test
    @DisplayName("execute: HTTP code does not match — marks result as HTTP_STATUS_MISMATCH")
    void execute_shouldMarkHttpStatusMismatchWhenHttpCodeDiffers() {
        // Given
        Check check = new Check();
        check.setId(2L);
        RestApiProfile profile = new RestApiProfile();
        profile.setExpectedHttpCode(200);
        check.attachProfile(profile, CheckType.REST_API);

        ResponseEntity<String> responseEntity =
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("error-body");

        when(restRequestFactory.prepare(profile)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.toEntity(String.class)).thenReturn(responseEntity);

        ArgumentCaptor<String> detailsCaptor = ArgumentCaptor.forClass(String.class);

        // When
        strategy.execute(check, checkResult);

        // Then
        verify(restRequestFactory).prepare(profile);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).onStatus(any(), any());
        verify(responseSpec).toEntity(String.class);
        verify(checkResult).markHttpStatusMismatchFailure(detailsCaptor.capture());
        verify(checkResult, never()).markSucceeded(anyString());
        verify(checkResult, never()).markErrorFailure(anyString());
        verify(checkResult, never()).markTimeoutFailure(anyString());

        String details = detailsCaptor.getValue();
        assertTrue(details.contains("Expected HTTP status = 200"));
        assertTrue(details.contains("received HTTP status = 500"));
        assertTrue(details.contains("error-body"));
    }

    @Test
    @DisplayName("execute: on timeout (TimeoutDetector.isTimeout == true) marks result as TimeoutFailure")
    void execute_shouldMarkTimeoutFailureWhenTimeoutExceptionOccurs() throws Exception {
        // Given
        Check check = new Check();
        check.setId(3L);
        RestApiProfile profile = new RestApiProfile();
        check.attachProfile(profile, CheckType.REST_API);

        SocketTimeoutException rootCause = new SocketTimeoutException("Read timed out");
        RuntimeException wrapper = new RuntimeException("wrapper", rootCause);

        when(restRequestFactory.prepare(profile)).thenThrow(wrapper);

        // When
        strategy.execute(check, checkResult);

        // Then
        // Branch where TimeoutDetector.isTimeout(root) == true -> markTimeoutFailure
        verify(restRequestFactory).prepare(profile);
        verify(checkResult).markTimeoutFailure("wrapper");
        verify(checkResult, never()).markErrorFailure(anyString());
        verify(checkResult, never()).markSucceeded(anyString());
        verify(checkResult, never()).markHttpStatusMismatchFailure(anyString());
    }

    @Test
    @DisplayName("execute: on any other error marks result as ErrorFailure")
    void execute_shouldMarkErrorFailureWhenNonTimeoutExceptionOccurs() {
        // Given
        Check check = new Check();
        check.setId(4L);
        RestApiProfile profile = new RestApiProfile();
        check.attachProfile(profile, CheckType.REST_API);

        RuntimeException exception = new RuntimeException("boom");

        when(restRequestFactory.prepare(profile)).thenThrow(exception);

        // When
        strategy.execute(check, checkResult);

        // Then
        verify(restRequestFactory).prepare(profile);
        verify(checkResult).markErrorFailure("boom");
        verify(checkResult, never()).markTimeoutFailure(anyString());
        verify(checkResult, never()).markSucceeded(anyString());
        verify(checkResult, never()).markHttpStatusMismatchFailure(anyString());
    }
}
