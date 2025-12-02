package io.github.rxtcp.healthchecker.service.processor.strategy;

import io.github.rxtcp.healthchecker.common.net.TimeoutDetector;
import io.github.rxtcp.healthchecker.domain.CheckType;
import io.github.rxtcp.healthchecker.entity.Check;
import io.github.rxtcp.healthchecker.entity.CheckResult;
import io.github.rxtcp.healthchecker.entity.RestApiProfile;
import io.github.rxtcp.healthchecker.integration.http.RestRequestFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Strategy for REST API checks ({@link CheckType#REST_API}).
 */
@Service
public class RestApiCheckStrategy implements CheckStrategy {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestApiCheckStrategy.class);

    /**
     * Factory for building {@link RestClient} requests from a {@link RestApiProfile}.
     */
    private final RestRequestFactory restRequestFactory;

    /**
     * Creates a new REST API check strategy backed by the given {@link RestRequestFactory}.
     *
     * @param restRequestFactory factory for preparing REST requests
     */
    @Autowired
    public RestApiCheckStrategy(RestRequestFactory restRequestFactory) {
        this.restRequestFactory = restRequestFactory;
    }

    /**
     * Returns the check type supported by this strategy.
     *
     * @return {@link CheckType#REST_API}
     */
    @Override
    public CheckType getType() {
        return CheckType.REST_API;
    }

    /**
     * Executes a REST API check.
     *
     * <p>The method:</p>
     * <ol>
     *   <li>Extracts the {@link RestApiProfile} from the {@link Check};</li>
     *   <li>Builds and executes an HTTP request using {@link RestRequestFactory};</li>
     *   <li>Maps the HTTP response to a successful or failed {@link CheckResult};</li>
     *   <li>On exceptions, maps them to timeout or generic error failures.</li>
     * </ol>
     *
     * @param check       check configuration and profile holder
     * @param checkResult mutable result object to be updated with the outcome
     */
    @Override
    public void execute(Check check, CheckResult checkResult) {
        RestApiProfile restApiProfile = (RestApiProfile) check.getProfile();
        try {
            LOGGER.info("Check id={}. REST API profile: {}", restApiProfile.getCheck().id(), restApiProfile);
            RestClient.RequestBodySpec spec = restRequestFactory.prepare(restApiProfile);
            ResponseEntity<String> responseEntity = spec.retrieve()
                    .onStatus(HttpStatusCode::isError, (HttpRequest request, ClientHttpResponse response) -> {
                    })
                    .toEntity(String.class);
            LOGGER.info("Check id={}. HTTP response received: status = {}, body = {}",
                    restApiProfile.getCheck().id(), responseEntity.getStatusCode(), responseEntity.getBody());
            buildCheckResult(restApiProfile, checkResult, responseEntity);
        } catch (Exception exception) {
            buildFailedCheckResult(restApiProfile, checkResult, exception);
        }
    }

    /**
     * Compares the actual HTTP status with the expected one and fills the result accordingly.
     *
     * <p>If the actual status matches {@link RestApiProfile#getExpectedHttpCode()},
     * the result is marked as succeeded and the response body is stored as details.
     * Otherwise the result is marked as an HTTP status mismatch with a descriptive message.</p>
     *
     * @param restApiProfile REST API profile used for the check
     * @param checkResult    result to update
     * @param responseEntity HTTP response received from the remote endpoint
     */
    private void buildCheckResult(RestApiProfile restApiProfile, CheckResult checkResult,
                                  ResponseEntity<String> responseEntity) {
        int expectedHttpCode = restApiProfile.getExpectedHttpCode();
        int actualHttpCode = responseEntity.getStatusCode().value();

        if (actualHttpCode == expectedHttpCode) {
            checkResult.markSucceeded(responseEntity.getBody());
            return;
        }

        checkResult.markHttpStatusMismatchFailure("Expected HTTP status = %d, but received HTTP status = %d. %s"
                        .formatted(expectedHttpCode, actualHttpCode, responseEntity.getBody())
        );

    }

    /**
     * Maps execution exceptions to failure reasons (timeout vs generic error) and updates the result.
     *
     * <p>The most specific cause is inspected using {@link NestedExceptionUtils#getMostSpecificCause(Throwable)}.
     * If {@link TimeoutDetector#isTimeout(Throwable)} returns {@code true}, the result is marked as a
     * timeout failure; otherwise it is marked as a generic error failure.</p>
     *
     * @param restApiProfile REST API profile used for the check
     * @param checkResult    result to update
     * @param exception      exception thrown during request preparation or execution
     */
    private void buildFailedCheckResult(RestApiProfile restApiProfile, CheckResult checkResult,
                                        Exception exception) {
        final Throwable root = NestedExceptionUtils.getMostSpecificCause(exception);

        if (TimeoutDetector.isTimeout(root)) {
            LOGGER.error("Check id={}. TIMEOUT: {}", restApiProfile.getCheck().id(), root, root);
            checkResult.markTimeoutFailure(exception.getMessage());
            return;
        }

        LOGGER.error("Check id={}. ERROR:", restApiProfile.getCheck().id(), exception);
        checkResult.markErrorFailure(exception.getMessage());
    }
}
