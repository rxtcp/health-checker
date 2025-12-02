package io.github.rxtcp.healthchecker.domain;

/**
 * HTTP method of the request.
 */
public enum HttpMethod {

    /**
     * Retrieve a resource.
     */
    GET,

    /**
     * Create a resource or invoke an operation.
     */
    POST,

    /**
     * Fully update an existing resource.
     */
    PUT
}
