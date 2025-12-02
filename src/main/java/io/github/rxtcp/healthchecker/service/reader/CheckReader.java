package io.github.rxtcp.healthchecker.service.reader;

import io.github.rxtcp.healthchecker.entity.Check;

import java.util.List;

/**
 * Abstraction for reading {@link Check} instances from a data source.
 */
public interface CheckReader {

    /**
     * Returns identifiers of checks whose scheduled execution time has come.
     *
     * <p>The exact definition of "due" is implementation-specific
     * (for example, based on {@code enabled} flag and {@code nextRunAt}).</p>
     *
     * @return list of identifiers of checks that are ready to be executed
     */
    List<Long> findDueIds();

    /**
     * Finds a check together with the required profile by its identifier.
     *
     * <p>The behavior in case the record is not found is left to the implementation
     * (for example, it may return {@code null} or throw an exception).</p>
     *
     * @param id identifier of the check
     * @return {@link Check} instance with its profile loaded
     */
    Check findWithProfileById(long id);
}
