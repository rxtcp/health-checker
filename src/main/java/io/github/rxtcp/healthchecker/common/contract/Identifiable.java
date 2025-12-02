package io.github.rxtcp.healthchecker.common.contract;

/**
 * Contract for objects that expose a unique identifier.
 *
 * <p>The identifier may be {@code null} until it is assigned
 * (for example, before the entity is persisted).</p>
 *
 * @param <T> type of the identifier (for example, {@link java.util.UUID} or {@link Long})
 */
public interface Identifiable<T> {

    /**
     * Returns the unique identifier of this entity.
     *
     * @return identifier value, or {@code null} if it has not been assigned yet
     */
    T id();
}
