package io.github.rxtcp.healthchecker.repository;

import io.github.rxtcp.healthchecker.entity.Check;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Check} entities.
 *
 * <p>Provides query methods for locating checks that are due for execution
 * and for loading checks together with their profiles.</p>
 */
@Repository
public interface CheckRepository extends JpaRepository<Check, Long> {

    /**
     * Returns identifiers of active checks whose execution time has come by the given moment.
     *
     * <p>A check is considered due when:</p>
     * <ul>
     *   <li>{@code enabled = true}, and</li>
     *   <li>{@code nextRunAt &le; atTime}.</li>
     * </ul>
     *
     * @param atTime reference point in time
     * @return list of identifiers of due checks
     */
    @Query("""
            select c.id
            from Check c
            where c.enabled = true
              and c.nextRunAt <= :atTime
            """)
    List<Long> findDueCheckIds(@Param("atTime") LocalDateTime atTime);

    /**
     * Returns identifiers of active checks that are due at the current moment.
     *
     * <p>Delegates to {@link #findDueCheckIds(LocalDateTime)} using {@link LocalDateTime#now()}.</p>
     *
     * @return list of identifiers of checks that are due now
     */
    default List<Long> findDueCheckIdsNow() {
        return findDueCheckIds(LocalDateTime.now());
    }

    /**
     * Finds a check by id and fetches its profile eagerly.
     *
     * <p>Uses an {@link EntityGraph} to load the {@code profile} association in a single query.</p>
     *
     * @param id identifier of the check (must not be {@code null})
     * @return an {@link Optional} containing the check with its profile,
     * or empty if no such entity exists
     */
    @EntityGraph(attributePaths = "profile")
    Optional<Check> findWithProfileById(@NonNull Long id);
}
