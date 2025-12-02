package io.github.rxtcp.healthchecker.entity.support;

import io.github.rxtcp.healthchecker.common.contract.Identifiable;
import org.hibernate.Hibernate;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

/**
 * Utility methods for working with Hibernate entities.
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Null-safe helpers that do not initialize lazy proxies.</li>
 *   <li>Support for both real entities and {@link HibernateProxy} instances.</li>
 * </ul>
 */
public final class HibernateEntityUtil {

    private HibernateEntityUtil() {
    }

    /**
     * Returns the identifier of the given entity as a value of the requested type.
     *
     * <p>Behavior:</p>
     * <ul>
     *   <li>{@code null} → {@code null};</li>
     *   <li>{@link HibernateProxy} → ID from {@code HibernateLazyInitializer} (without initializing the proxy);</li>
     *   <li>{@link Identifiable} → {@link Identifiable#id()};</li>
     *   <li>otherwise → {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param entity the entity instance or proxy; may be {@code null}
     * @param idType expected identifier type
     * @param <T>    generic identifier type
     * @return the identifier value, or {@code null} if {@code entity == null}
     * @throws IllegalArgumentException if the given entity type is not supported
     * @implNote It is expected that the identifier type is typically {@link Long}.
     */
    public static <T> T idOf(Object entity, Class<T> idType) {
        return switch (entity) {
            case null -> null;
            case HibernateProxy proxy -> idType.cast(proxy.getHibernateLazyInitializer().getIdentifier());
            case Identifiable<?> identifiable -> idType.cast(identifiable.id());
            default -> throw new IllegalArgumentException("Unsupported entity type: " + entity.getClass());
        };
    }

    /**
     * Returns the simple class name of the underlying entity (unwrapping any Hibernate proxy).
     *
     * <p>For {@code null} returns the string {@code "null"}.</p>
     *
     * @param entity the entity instance or proxy; may be {@code null}
     * @return the simple class name without package or {@code "null"} if the entity is {@code null}
     */
    public static String simpleClassName(Object entity) {
        if (entity == null) {
            return Objects.toString(null);
        }
        return Hibernate.getClass(entity).getSimpleName();
    }
}
