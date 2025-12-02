package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.domain.CheckType;
import io.github.rxtcp.healthchecker.domain.HttpMethod;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestApiProfileTest {

    @Test
    @DisplayName("By default timeoutSeconds is initialized to 30")
    void defaultTimeoutSeconds_shouldBe30() {
        // Given
        RestApiProfile profile = new RestApiProfile();

        // When
        int timeout = profile.getTimeoutSeconds();

        // Then
        assertEquals(30, timeout);
    }

    @Test
    @DisplayName("RestApiProfile getters and setters correctly store and return values")
    void gettersAndSetters_shouldWorkCorrectly() {
        // Given
        RestApiProfile profile = new RestApiProfile();
        String url = "https://example.com/api";
        HttpMethod httpMethod = HttpMethod.GET;
        int timeoutSeconds = 45;
        String headers = "{\"X-Test\": \"1\"}";
        String requestBody = "{\"foo\": \"bar\"}";
        int expectedHttpCode = 201;
        Check check = new Check();
        check.setId(7L);
        CheckType type = CheckType.REST_API;

        // When
        profile.setId(5L);
        profile.setUrl(url);
        profile.setHttpMethod(httpMethod);
        profile.setTimeoutSeconds(timeoutSeconds);
        profile.setHeaders(headers);
        profile.setRequestBody(requestBody);
        profile.setExpectedHttpCode(expectedHttpCode);
        profile.setCheck(check);
        profile.setType(type);

        // Then
        assertEquals(5L, profile.id());
        assertEquals(url, profile.getUrl());
        assertEquals(httpMethod, profile.getHttpMethod());
        assertEquals(timeoutSeconds, profile.getTimeoutSeconds());
        assertEquals(headers, profile.getHeaders());
        assertEquals(requestBody, profile.getRequestBody());
        assertEquals(expectedHttpCode, profile.getExpectedHttpCode());
        assertSame(check, profile.getCheck());
        assertEquals(type, profile.getType());
    }

    @Test
    @DisplayName("toString: contains all key RestApiProfile fields")
    void toString_shouldContainAllRelevantFields() {
        // Given
        RestApiProfile profile = new RestApiProfile();
        profile.setId(9L);
        profile.setType(CheckType.REST_API);

        Check check = new Check();
        check.setId(4L);
        profile.setCheck(check);

        profile.setUrl("http://localhost:8080/ping");
        profile.setHttpMethod(HttpMethod.POST);
        profile.setTimeoutSeconds(10);
        profile.setHeaders("{\"Authorization\":\"token\"}");
        profile.setRequestBody("{\"ping\":true}");
        profile.setExpectedHttpCode(200);

        // When
        String result = profile.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.startsWith("RestApiProfile{"));
        assertTrue(result.contains("id=9"));
        assertTrue(result.contains("type=REST_API"));
        assertTrue(result.contains("checkId=4"));
        assertTrue(result.contains("url='http://localhost:8080/ping'"));
        assertTrue(result.contains("httpMethod=POST"));
        assertTrue(result.contains("timeoutSeconds=10"));
        assertTrue(result.contains("headers='{\\\"Authorization\\\":\\\"token\\\"'") // escaping may vary, main thing is contains
                || result.contains("headers='{\"Authorization\""));
        assertTrue(result.contains("requestBody='{\\\"ping\\\":true'")
                || result.contains("requestBody='{\"ping\""));
        assertTrue(result.contains("expectedHttpCode=200"));
    }

    @Test
    @DisplayName("toString: correctly handles null fields")
    void toString_shouldHandleNullFields() {
        // Given
        RestApiProfile profile = new RestApiProfile();

        // When
        String result = profile.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("url='null'"));
        assertTrue(result.contains("httpMethod=null"));
        assertTrue(result.contains("headers='null'"));
        assertTrue(result.contains("requestBody='null'"));
    }
}
