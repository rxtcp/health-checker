package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.common.contract.Identifiable;
import io.github.rxtcp.healthchecker.domain.CheckRunStatus;
import io.github.rxtcp.healthchecker.domain.FailureReason;
import io.github.rxtcp.healthchecker.entity.support.HibernateEntityUtil;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import org.hibernate.Hibernate;

import java.time.LocalDateTime;

import static io.github.rxtcp.healthchecker.domain.CheckRunStatus.FAILED;
import static io.github.rxtcp.healthchecker.domain.CheckRunStatus.SUCCEEDED;
import static io.github.rxtcp.healthchecker.domain.FailureReason.ERROR;
import static io.github.rxtcp.healthchecker.domain.FailureReason.HTTP_STATUS_MISMATCH;
import static io.github.rxtcp.healthchecker.domain.FailureReason.TIMEOUT;

/**
 * Result of a single health check execution.
 *
 * <p>Stores timestamps, execution status, failure reason (if any) and diagnostic details.
 * The associated {@link Check} may be {@code null} to allow keeping historical records
 * even after the check itself has been removed.</p>
 */
@Entity
@Table(name = "check_result")
public class CheckResult implements Identifiable<Long> {

    /**
     * Identifier (primary key).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Check that produced this result (lazy-loaded).
     *
     * <p>May be {@code null} when the result is kept for history while the check
     * has been deleted.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "check_id")
    private Check check;

    /**
     * Start timestamp of the check execution.
     */
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    /**
     * Finish timestamp of the check execution.
     */
    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    /**
     * Execution status of the check.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CheckRunStatus status;

    /**
     * Reason of failure, if the execution did not succeed.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "failure_reason")
    private FailureReason failureReason;

    /**
     * Human-readable details of the result or error.
     */
    @Column(name = "details")
    private String details;

    /**
     * Creates a new builder for constructing a fresh {@link CheckResult} instance.
     *
     * @return a new {@link CheckResultBuilder}
     */
    public static CheckResultBuilder builder() {
        return new CheckResultBuilder();
    }

    /**
     * Creates a builder that mutates and eventually returns the given {@link CheckResult} instance.
     *
     * @param checkResult existing result to be modified
     * @return a {@link CheckResultBuilder} operating on the supplied instance
     */
    public static CheckResultBuilder builder(CheckResult checkResult) {
        return new CheckResultBuilder(checkResult);
    }

    /**
     * Marks this result as successfully completed.
     *
     * <p>Sets status to {@link CheckRunStatus#SUCCEEDED}, clears the {@link #failureReason}
     * and replaces {@link #details} with the provided value.</p>
     *
     * @param details diagnostic details for the successful run
     */
    public void markSucceeded(String details) {
        this.status = SUCCEEDED;
        this.failureReason = null;
        this.details = details;
    }

    /**
     * Marks this result as failed due to a timeout.
     *
     * <p>Sets {@link #failureReason} to {@link FailureReason#TIMEOUT} and delegates
     * to {@link #markFailed(String)} to update status and details.</p>
     *
     * @param details diagnostic details for the timeout
     */
    public void markTimeoutFailure(String details) {
        this.failureReason = TIMEOUT;
        this.markFailed(details);
    }

    /**
     * Marks this result as failed due to an execution error.
     *
     * <p>Sets {@link #failureReason} to {@link FailureReason#ERROR} and delegates
     * to {@link #markFailed(String)} to update status and details.</p>
     *
     * @param details diagnostic details for the error
     */
    public void markErrorFailure(String details) {
        this.failureReason = ERROR;
        this.markFailed(details);
    }

    /**
     * Marks this result as failed due to an HTTP status code mismatch.
     *
     * <p>Sets {@link #failureReason} to {@link FailureReason#HTTP_STATUS_MISMATCH} and
     * delegates to {@link #markFailed(String)} to update status and details.</p>
     *
     * @param details diagnostic details for the mismatch
     */
    public void markHttpStatusMismatchFailure(String details) {
        this.failureReason = HTTP_STATUS_MISMATCH;
        this.markFailed(details);
    }

    /**
     * Marks this result as failed with the given details, keeping the current failure reason.
     *
     * <p>Sets status to {@link CheckRunStatus#FAILED} and replaces {@link #details}
     * with the provided value.</p>
     *
     * @param details diagnostic details for the failure
     */
    private void markFailed(String details) {
        this.status = FAILED;
        this.details = details;
    }

    /**
     * Returns the identifier of this result.
     *
     * @return result identifier
     */
    @Override
    public Long id() {
        return id;
    }

    /**
     * Sets the identifier of this result.
     *
     * @param id new identifier value
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the check associated with this result.
     *
     * @return {@link Check} or {@code null}
     */
    public Check getCheck() {
        return check;
    }

    /**
     * Sets the check associated with this result.
     *
     * @param check {@link Check} instance or {@code null}
     */
    public void setCheck(Check check) {
        this.check = check;
    }

    /**
     * Returns the start timestamp of the check execution.
     *
     * @return start timestamp
     */
    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    /**
     * Sets the start timestamp of the check execution.
     *
     * @param startedAt start timestamp
     */
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    /**
     * Returns the finish timestamp of the check execution.
     *
     * @return finish timestamp or {@code null} if the execution has not finished yet
     */
    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    /**
     * Sets the finish timestamp of the check execution.
     *
     * @param finishedAt finish timestamp
     */
    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    /**
     * Returns the execution status of the check.
     *
     * @return execution status
     */
    public CheckRunStatus getStatus() {
        return status;
    }

    /**
     * Sets the execution status of the check.
     *
     * @param status execution status
     */
    public void setStatus(CheckRunStatus status) {
        this.status = status;
    }

    /**
     * Returns the failure reason if the check did not succeed.
     *
     * @return failure reason or {@code null}
     */
    public FailureReason getFailureReason() {
        return failureReason;
    }

    /**
     * Sets the failure reason.
     *
     * @param failureReason failure reason or {@code null}
     */
    public void setFailureReason(FailureReason failureReason) {
        this.failureReason = failureReason;
    }

    /**
     * Returns textual details of the result or error.
     *
     * @return details string or {@code null}
     */
    public String getDetails() {
        return details;
    }

    /**
     * Sets textual details of the result or error.
     *
     * @param details details string
     */
    public void setDetails(String details) {
        this.details = details;
    }

    /**
     * Equality based on identifier with Hibernate proxy awareness.
     *
     * <p>Two instances are considered equal if:</p>
     * <ul>
     *   <li>their effective Hibernate classes are the same, and</li>
     *   <li>both have non-null identifiers that are equal.</li>
     * </ul>
     *
     * <p>Results without an identifier are never considered equal to each other.</p>
     *
     * @param o other object to compare with
     * @return {@code true} if both instances represent the same persisted result; {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        if (Hibernate.getClass(this) != Hibernate.getClass(o)) {
            return false;
        }

        Long thisId = HibernateEntityUtil.idOf(this, Long.class);
        Long otherId = HibernateEntityUtil.idOf(o, Long.class);
        return thisId != null && thisId.equals(otherId);
    }

    /**
     * Hash code based on the actual Hibernate class.
     *
     * <p>Uses {@link Hibernate#getClass(Object)} to stay consistent with the
     * proxy-aware {@link #equals(Object)} implementation.</p>
     *
     * @return hash code derived from the effective entity class
     */
    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

    /**
     * Diagnostic string representation of this result.
     *
     * <p>Includes id, associated check id, timestamps, status, failure reason and details.</p>
     *
     * @return string representation of the result
     */
    @Override
    public String toString() {
        return "CheckResult{"
                + "id=" + id
                + ", checkId=" + HibernateEntityUtil.idOf(check, Long.class)
                + ", startedAt=" + startedAt
                + ", finishedAt=" + finishedAt
                + ", status=" + status
                + ", failureReason=" + failureReason
                + ", details='" + details + '\''
                + '}';
    }

    /**
     * Builder for {@link CheckResult} instances.
     *
     * <p>Can either create a new {@link CheckResult} or modify an existing one
     * (when constructed via {@link CheckResult#builder(CheckResult)}).</p>
     */
    public static final class CheckResultBuilder {

        private final CheckResult checkResult;

        /**
         * Creates a builder that manages a new {@link CheckResult} instance.
         */
        public CheckResultBuilder() {
            checkResult = new CheckResult();
        }

        /**
         * Creates a builder that operates on the given existing {@link CheckResult}.
         *
         * @param other existing instance to modify
         */
        public CheckResultBuilder(CheckResult other) {
            this.checkResult = other;
        }

        /**
         * Sets the identifier of the managed {@link CheckResult}.
         *
         * @param id identifier value
         * @return this builder for method chaining
         */
        public CheckResultBuilder id(Long id) {
            checkResult.setId(id);
            return this;
        }

        /**
         * Sets the check associated with the managed {@link CheckResult}.
         *
         * @param check check instance
         * @return this builder for method chaining
         */
        public CheckResultBuilder check(Check check) {
            checkResult.setCheck(check);
            return this;
        }

        /**
         * Sets the start timestamp of the managed {@link CheckResult}.
         *
         * @param startedAt start timestamp
         * @return this builder for method chaining
         */
        public CheckResultBuilder startedAt(LocalDateTime startedAt) {
            checkResult.setStartedAt(startedAt);
            return this;
        }

        /**
         * Sets the finish timestamp of the managed {@link CheckResult}.
         *
         * @param finishedAt finish timestamp
         * @return this builder for method chaining
         */
        public CheckResultBuilder finishedAt(LocalDateTime finishedAt) {
            checkResult.setFinishedAt(finishedAt);
            return this;
        }

        /**
         * Sets the execution status of the managed {@link CheckResult}.
         *
         * @param status execution status
         * @return this builder for method chaining
         */
        public CheckResultBuilder status(CheckRunStatus status) {
            checkResult.setStatus(status);
            return this;
        }

        /**
         * Sets the failure reason of the managed {@link CheckResult}.
         *
         * @param failureReason failure reason or {@code null}
         * @return this builder for method chaining
         */
        public CheckResultBuilder failureReason(FailureReason failureReason) {
            checkResult.setFailureReason(failureReason);
            return this;
        }

        /**
         * Sets the details field of the managed {@link CheckResult}.
         *
         * @param details diagnostic details
         * @return this builder for method chaining
         */
        public CheckResultBuilder details(String details) {
            checkResult.setDetails(details);
            return this;
        }

        /**
         * Returns the underlying {@link CheckResult} instance.
         *
         * @return built (or modified) {@link CheckResult}
         */
        public CheckResult build() {
            return checkResult;
        }
    }
}
