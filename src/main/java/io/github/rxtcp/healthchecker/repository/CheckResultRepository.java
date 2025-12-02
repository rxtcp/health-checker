package io.github.rxtcp.healthchecker.repository;

import io.github.rxtcp.healthchecker.entity.CheckResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for accessing {@link CheckResult} entities.
 *
 * <p>Provides basic CRUD operations for check execution results.
 * The identifier type is {@link Long}.</p>
 */
@Repository
public interface CheckResultRepository extends JpaRepository<CheckResult, Long> {
}
