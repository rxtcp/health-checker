package io.github.rxtcp.healthchecker.integration.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.rxtcp.healthchecker.domain.HttpMethod;
import io.github.rxtcp.healthchecker.entity.RestApiProfile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Factory that prepares {@link RestClient.RequestBodySpec} based on a {@link RestApiProfile}.
 *
 * <p>Configures:</p>
 * <ul>
 *   <li>HTTP method and URL;</li>
 *   <li>headers parsed from JSON;</li>
 *   <li>connection and read timeouts;</li>
 *   <li>request body for methods where it is applicable.</li>
 * </ul>
 *
 * <p>Thread-safe: uses {@link RestClient.Builder#clone()} per request and a thread-safe
 * {@link ObjectMapper} instance.</p>
 */
@Component
public class RestRequestFactory {

    /**
     * HTTP methods for which a request body is allowed.
     */
    private static final EnumSet<HttpMethod> METHODS_WITH_BODY = EnumSet.of(
            HttpMethod.POST, HttpMethod.PUT
    );

    /**
     * Explicit type for JSON headers of the form:
     * {@code {"Header":["v1","v2"], ...}}.
     */
    private static final TypeReference<Map<String, List<String>>> HEADERS_TYPE = new TypeReference<>() {
    };

    private final RestClient.Builder restClientBuilder;
    private final ObjectMapper objectMapper;

    /**
     * Creates a new {@link RestRequestFactory}.
     *
     * @param restClientBuilder base {@link RestClient.Builder} used as a prototype
     * @param objectMapper      shared {@link ObjectMapper} used to parse JSON headers
     */
    public RestRequestFactory(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.restClientBuilder = restClientBuilder;
        this.objectMapper = objectMapper;
    }

    /**
     * Copies header values into the target {@link HttpHeaders}, skipping {@code null} and empty values.
     *
     * @param target  target Spring headers
     * @param headers source map of header name to list of values
     */
    private static void copyHeaders(HttpHeaders target, Map<String, List<String>> headers) {
        if (headers == null || headers.isEmpty()) {
            return;
        }
        headers.forEach((String name, List<String> values) -> {
            if (values != null && !values.isEmpty()) {
                target.addAll(name, values);
            }
        });
    }

    /**
     * Maps a domain {@link HttpMethod} to {@link org.springframework.http.HttpMethod}.
     *
     * @param method domain HTTP method
     * @return corresponding Spring HTTP method
     */
    private static org.springframework.http.HttpMethod toSpringMethod(HttpMethod method) {
        return switch (method) {
            case GET -> org.springframework.http.HttpMethod.GET;
            case POST -> org.springframework.http.HttpMethod.POST;
            case PUT -> org.springframework.http.HttpMethod.PUT;
        };
    }

    /**
     * Builds a request specification without executing it.
     *
     * <p>The specification is configured according to the supplied {@link RestApiProfile}:
     * URL, HTTP method, headers, timeouts and optional body.</p>
     *
     * @param profile REST API profile containing URL, method, headers (JSON), timeouts and body
     * @return prepared {@link RestClient.RequestBodySpec} ready for execution
     * @throws IllegalArgumentException if JSON parsing of headers fails
     * @apiNote Headers format: {@code {"Header-Name":["v1","v2"]}}
     */
    public RestClient.RequestBodySpec prepare(RestApiProfile profile) {
        final RestClient client = buildClient(profile);
        final Map<String, List<String>> headers = parseHeaders(profile.getHeaders());

        RestClient.RequestBodySpec spec = client
                .method(toSpringMethod(profile.getHttpMethod()))
                .uri(profile.getUrl())
                .headers(h -> copyHeaders(h, headers));

        if (METHODS_WITH_BODY.contains(profile.getHttpMethod()) && profile.getRequestBody() != null) {
            spec = spec.body(profile.getRequestBody());
        }

        return spec;
    }

    /**
     * Creates an isolated {@link RestClient} instance configured with timeouts from the profile.
     *
     * <ul>
     *   <li>{@code connectTimeout} is configured at the {@link HttpClient} level;</li>
     *   <li>{@code readTimeout} is configured at the {@link JdkClientHttpRequestFactory} level.</li>
     * </ul>
     *
     * @param profile source of timeout configuration
     * @return new {@link RestClient} built from {@link RestClient.Builder#clone()}
     * @implNote {@code writeTimeout} can be enabled once the Spring version supports it,
     * see corresponding comment in the code when upgrading.
     */
    private RestClient buildClient(RestApiProfile profile) {
        final int timeoutSec = profile.getTimeoutSeconds();
        final var timeout = Duration.ofSeconds(timeoutSec);

        var httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();

        var jdkClientHttpRequestFactory = new JdkClientHttpRequestFactory(httpClient);
        jdkClientHttpRequestFactory.setReadTimeout(timeout);

        return restClientBuilder.clone()
                .requestFactory(jdkClientHttpRequestFactory)
                .build();
    }

    /**
     * Parses JSON representation of HTTP headers.
     *
     * @param raw JSON string, e.g. {@code {"Accept":["application/json"]}}
     * @return headers map; an empty map if the string is {@code null} or blank
     * @throws IllegalArgumentException if the JSON cannot be parsed
     */
    private Map<String, List<String>> parseHeaders(String raw) {
        if (raw == null || raw.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(raw, HEADERS_TYPE);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException(
                    "Failed to parse JSON headers. Raw data: %s. Exception: %s"
                            .formatted(raw, exception.getMessage()),
                    exception
            );
        }
    }
}
