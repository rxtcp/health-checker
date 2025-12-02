package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.domain.HttpMethod;
import io.github.rxtcp.healthchecker.entity.support.HibernateEntityUtil;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Profile for a REST API check (subtype of {@link AbstractCheckProfile}).
 *
 * <p>Mapped using JOINED inheritance with discriminator value {@code REST_API}.</p>
 */
@Entity
@Table(name = "check_rest_api")
@DiscriminatorValue("REST_API")
@PrimaryKeyJoinColumn(name = "id", foreignKey = @ForeignKey(name = "fk_h_check_rest_api__profile"))
public class RestApiProfile extends AbstractCheckProfile {

    /**
     * Default request timeout in seconds.
     */
    private static final int TIMEOUT_SECONDS = 30;

    /**
     * Target URL of the REST endpoint.
     */
    @NotBlank
    @Column(name = "url", nullable = false)
    private String url;

    /**
     * HTTP method used for the request.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "http_method_code", nullable = false, length = 10)
    private HttpMethod httpMethod;

    /**
     * Request timeout in seconds.
     *
     * <p>Allowed range: {@code 1..600}. Default value: {@value #TIMEOUT_SECONDS}.</p>
     */
    @Min(1)
    @Max(600)
    @Column(name = "timeout_seconds", nullable = false)
    private int timeoutSeconds = TIMEOUT_SECONDS;

    /**
     * Request headers in JSON representation.
     */
    @Column(name = "headers")
    private String headers;

    /**
     * Optional request body.
     */
    @Column(name = "request_body")
    private String requestBody;

    /**
     * Expected HTTP status code of the response.
     *
     * <p>Allowed range: {@code 100..599}.</p>
     */
    @Min(100)
    @Max(599)
    @Column(name = "expected_http_code", nullable = false)
    private int expectedHttpCode;

    /**
     * Returns the target URL of the REST endpoint.
     *
     * @return request URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the target URL of the REST endpoint.
     *
     * @param url request URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Returns the HTTP method used for the request.
     *
     * @return HTTP method
     */
    public HttpMethod getHttpMethod() {
        return httpMethod;
    }

    /**
     * Sets the HTTP method used for the request.
     *
     * @param httpMethod HTTP method
     */
    public void setHttpMethod(HttpMethod httpMethod) {
        this.httpMethod = httpMethod;
    }

    /**
     * Returns the request timeout in seconds.
     *
     * @return timeout in seconds
     */
    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    /**
     * Sets the request timeout in seconds.
     *
     * @param timeoutSeconds timeout in seconds
     */
    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    /**
     * Returns the request headers as JSON.
     *
     * @return headers JSON or {@code null}
     */
    public String getHeaders() {
        return headers;
    }

    /**
     * Sets the request headers as JSON.
     *
     * @param headers headers JSON
     */
    public void setHeaders(String headers) {
        this.headers = headers;
    }

    /**
     * Returns the request body.
     *
     * @return request body or {@code null}
     */
    public String getRequestBody() {
        return requestBody;
    }

    /**
     * Sets the request body.
     *
     * @param requestBody request body
     */
    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    /**
     * Returns the expected HTTP status code.
     *
     * @return expected HTTP status code
     */
    public int getExpectedHttpCode() {
        return expectedHttpCode;
    }

    /**
     * Sets the expected HTTP status code.
     *
     * @param expectedHttpCode expected HTTP status code
     */
    public void setExpectedHttpCode(int expectedHttpCode) {
        this.expectedHttpCode = expectedHttpCode;
    }

    /**
     * Diagnostic string representation of this profile.
     *
     * <p>Includes profile id, type, owning check id and core REST configuration fields.</p>
     *
     * @return string representation of the profile
     */
    @Override
    public String toString() {
        return "RestApiProfile{"
                + "id=" + id()
                + ", type=" + getType()
                + ", checkId=" + HibernateEntityUtil.idOf(getCheck(), Long.class)
                + ", url='" + url + '\''
                + ", httpMethod=" + httpMethod
                + ", timeoutSeconds=" + timeoutSeconds
                + ", headers='" + headers + '\''
                + ", requestBody='" + requestBody + '\''
                + ", expectedHttpCode=" + expectedHttpCode
                + '}';
    }
}
