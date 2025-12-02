package io.github.rxtcp.healthchecker.integration.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.rxtcp.healthchecker.domain.HttpMethod;
import io.github.rxtcp.healthchecker.entity.RestApiProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestRequestFactoryTest {

    @Mock
    private RestClient.Builder restClientBuilder;

    @Mock
    private RestClient.Builder clonedBuilder;

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private RestClient.RequestBodySpec requestBodySpec;

    private RestRequestFactory factory;

    @BeforeEach
    void setUp() {
        // Given
        factory = new RestRequestFactory(restClientBuilder, new ObjectMapper());

        when(restClientBuilder.clone()).thenReturn(clonedBuilder);
        when(clonedBuilder.requestFactory(any(JdkClientHttpRequestFactory.class))).thenReturn(clonedBuilder);
        when(clonedBuilder.build()).thenReturn(restClient);
    }

    @Test
    @DisplayName("prepare: GET, headers = null, body is ignored")
    void prepare_shouldConfigureGetWithoutBodyAndHeaders() {
        // Given
        RestApiProfile profile = new RestApiProfile();
        profile.setUrl("http://localhost/test");
        profile.setHttpMethod(HttpMethod.GET);
        profile.setTimeoutSeconds(12);
        profile.setHeaders(null);
        profile.setRequestBody("ignored");

        HttpHeaders capturedHeaders = new HttpHeaders();

        when(restClient.method(any(org.springframework.http.HttpMethod.class)))
                .thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString()))
                .thenReturn(requestBodySpec);

        doAnswer((InvocationOnMock invocation) -> {
            @SuppressWarnings("unchecked")
            Consumer<HttpHeaders> consumer = invocation.getArgument(0);
            consumer.accept(capturedHeaders);
            return requestBodySpec;
        }).when(requestBodySpec).headers(any());

        ArgumentCaptor<JdkClientHttpRequestFactory> requestFactoryCaptor =
                ArgumentCaptor.forClass(JdkClientHttpRequestFactory.class);

        // When
        RestClient.RequestBodySpec spec = factory.prepare(profile);

        // Then
        assertNotNull(spec);
        assertTrue(capturedHeaders.isEmpty(), "Headers must not be added when headers is null");
        verify(requestBodySpec, never()).body(any());
        verify(restClient).method(org.springframework.http.HttpMethod.GET);
        verify(restClientBuilder).clone();
        verify(clonedBuilder).requestFactory(requestFactoryCaptor.capture());
        assertNotNull(requestFactoryCaptor.getValue());
    }

    @Test
    @DisplayName("prepare: POST with body and JSON headers, only non-empty values are copied")
    void prepare_shouldSetBodyAndCopyHeadersFromJsonForPost() {
        // Given
        RestApiProfile profile = new RestApiProfile();
        profile.setUrl("http://localhost/post");
        profile.setHttpMethod(HttpMethod.POST);
        profile.setTimeoutSeconds(5);
        profile.setHeaders("{\"X-Null\":null,\"X-Empty\":[],\"X-Test\":[\"v1\",\"v2\"]}");
        profile.setRequestBody("payload");

        HttpHeaders capturedHeaders = new HttpHeaders();

        when(restClient.method(any(org.springframework.http.HttpMethod.class)))
                .thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString()))
                .thenReturn(requestBodySpec);

        doAnswer((InvocationOnMock invocation) -> {
            @SuppressWarnings("unchecked")
            Consumer<HttpHeaders> consumer = invocation.getArgument(0);
            consumer.accept(capturedHeaders);
            return requestBodySpec;
        }).when(requestBodySpec).headers(any());

        when(requestBodySpec.body("payload")).thenReturn(requestBodySpec);

        // When
        RestClient.RequestBodySpec spec = factory.prepare(profile);

        // Then
        assertNotNull(spec);
        assertEquals(List.of("v1", "v2"), capturedHeaders.get("X-Test"));
        assertFalse(capturedHeaders.containsKey("X-Null"), "Header with null value must not be added");
        assertFalse(capturedHeaders.containsKey("X-Empty"), "Header with empty list value must not be added");
        verify(requestBodySpec).body("payload");
        verify(restClient).method(org.springframework.http.HttpMethod.POST);
    }

    @Test
    @DisplayName("prepare: PUT without body and with blank headers — headers are ignored, body is not set")
    void prepare_shouldNotSetBodyWhenPutAndBodyIsNullAndBlankHeaders() {
        // Given
        RestApiProfile profile = new RestApiProfile();
        profile.setUrl("http://localhost/put");
        profile.setHttpMethod(HttpMethod.PUT);
        profile.setTimeoutSeconds(7);
        profile.setHeaders("   ");
        profile.setRequestBody(null);

        HttpHeaders capturedHeaders = new HttpHeaders();

        when(restClient.method(any(org.springframework.http.HttpMethod.class)))
                .thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString()))
                .thenReturn(requestBodySpec);

        doAnswer((InvocationOnMock invocation) -> {
            @SuppressWarnings("unchecked")
            Consumer<HttpHeaders> consumer = invocation.getArgument(0);
            consumer.accept(capturedHeaders);
            return requestBodySpec;
        }).when(requestBodySpec).headers(any());

        // When
        RestClient.RequestBodySpec spec = factory.prepare(profile);

        // Then
        assertNotNull(spec);
        assertTrue(capturedHeaders.isEmpty(), "Empty/blank headers must be ignored");
        verify(requestBodySpec, never()).body(any());
        verify(restClient).method(org.springframework.http.HttpMethod.PUT);
    }

    @Test
    @DisplayName("prepare: invalid headers JSON -> IllegalArgumentException with the original string")
    void prepare_shouldThrowIllegalArgumentExceptionWhenHeadersJsonInvalid() {
        // Given
        RestApiProfile profile = new RestApiProfile();
        profile.setUrl("http://localhost/invalid");
        profile.setHttpMethod(HttpMethod.GET);
        profile.setTimeoutSeconds(10);
        profile.setHeaders("not-a-json");

        // When
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> factory.prepare(profile)
        );

        // Then
        assertTrue(exception.getMessage().contains("Failed to parse JSON headers"));
        assertTrue(exception.getMessage().contains("not-a-json"));
    }
}
