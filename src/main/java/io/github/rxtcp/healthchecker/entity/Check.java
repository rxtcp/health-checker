package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.common.contract.Identifiable;
import io.github.rxtcp.healthchecker.domain.CheckType;
import io.github.rxtcp.healthchecker.entity.support.HibernateEntityUtil;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.Hibernate;

import java.time.LocalDateTime;

/**
 * Integration check scheduled for execution.
 *
 * <p>Represents a scheduler entity with:</p>
 * <ul>
 *   <li>a {@code 1:1} relationship to a check profile, and</li>
 *   <li>a unique name within the system.</li>
 * </ul>
 */
@Entity
@Table(
        name = "check",
        uniqueConstraints = @UniqueConstraint(name = "uq_h_check__name", columnNames = "name")
)
public class Check implements Identifiable<Long> {

    /**
     * Identifier (primary key).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Unique check name (maximum length: 250 characters).
     */
    @NotBlank
    @Column(name = "name", nullable = false, length = 250)
    private String name;

    /**
     * Human-readable description (maximum length: 1000 characters).
     */
    @Column(name = "description", length = 1000)
    private String description;

    /**
     * {@code true} if the check is enabled in the scheduler.
     */
    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    /**
     * Execution interval in minutes.
     *
     * <p>Allowed range: {@code 1..10080} (up to 7 days).</p>
     */
    @Min(1)
    @Max(10080)
    @Column(name = "run_interval_min", nullable = false)
    private int runIntervalMin;

    /**
     * Timestamp of the next scheduled run.
     */
    @Column(name = "next_run_at", nullable = false)
    private LocalDateTime nextRunAt;

    /**
     * Type of the check.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type_code", nullable = false)
    private CheckType type;

    /**
     * Check profile containing type-specific configuration.
     */
    @OneToOne(mappedBy = "check", cascade = CascadeType.ALL, orphanRemoval = true)
    private AbstractCheckProfile profile;

    /**
     * Attaches the given profile to this check and sets the check type.
     *
     * <p>The method:</p>
     * <ul>
     *   <li>assigns the provided {@code type} to this check,</li>
     *   <li>sets {@code this.profile} to the given profile,</li>
     *   <li>establishes the back-reference {@code profile.check = this},</li>
     *   <li>returns the same profile instance for fluent usage.</li>
     * </ul>
     *
     * @param profile profile to attach
     * @param type    type to assign to this check
     * @param <P>     concrete profile type
     * @return the attached profile
     */
    public <P extends AbstractCheckProfile> P attachProfile(P profile, CheckType type) {
        this.type = type;
        this.profile = profile;
        profile.setCheck(this);
        return profile;
    }

    @Override
    public Long id() {
        return id;
    }

    /**
     * Sets the identifier of this check.
     *
     * @param id new identifier value
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the unique name of this check.
     *
     * @return check name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the unique name of this check.
     *
     * @param name check name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of this check.
     *
     * @return description text or {@code null}
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of this check.
     *
     * @param description description text, may be {@code null}
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Indicates whether this check is enabled in the scheduler.
     *
     * @return {@code true} if enabled; {@code false} otherwise
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Enables or disables this check in the scheduler.
     *
     * @param enabled {@code true} to enable; {@code false} to disable
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Returns the execution interval in minutes.
     *
     * @return interval in minutes
     */
    public int getRunIntervalMin() {
        return runIntervalMin;
    }

    /**
     * Sets the execution interval in minutes.
     *
     * @param runIntervalMin interval in minutes
     */
    public void setRunIntervalMin(int runIntervalMin) {
        this.runIntervalMin = runIntervalMin;
    }

    /**
     * Returns the timestamp of the next scheduled run.
     *
     * @return next run timestamp
     */
    public LocalDateTime getNextRunAt() {
        return nextRunAt;
    }

    /**
     * Sets the timestamp of the next scheduled run.
     *
     * @param nextRunAt next run timestamp
     */
    public void setNextRunAt(LocalDateTime nextRunAt) {
        this.nextRunAt = nextRunAt;
    }

    /**
     * Returns the type of this check.
     *
     * @return check type
     */
    public CheckType getType() {
        return type;
    }

    /**
     * Sets the type of this check.
     *
     * @param type check type
     */
    public void setType(CheckType type) {
        this.type = type;
    }

    /**
     * Returns the profile associated with this check.
     *
     * @return check profile
     */
    public AbstractCheckProfile getProfile() {
        return profile;
    }

    /**
     * Sets the profile associated with this check.
     *
     * @param profile check profile
     */
    public void setProfile(AbstractCheckProfile profile) {
        this.profile = profile;
    }

    /**
     * Equality based on identifier with Hibernate proxy awareness.
     *
     * <p>Two entities are considered equal if:</p>
     * <ul>
     *   <li>their effective Hibernate classes are the same, and</li>
     *   <li>both have non-null identifiers that are equal.</li>
     * </ul>
     *
     * <p>Entities without an identifier are never considered equal to each other.</p>
     *
     * @param o other object to compare with
     * @return {@code true} if the objects represent the same persisted entity; {@code false} otherwise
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
     * <p>Uses {@link Hibernate#getClass(Object)} to remain consistent with the
     * proxy-aware {@link #equals(Object)} implementation.</p>
     *
     * @return hash code derived from the effective entity class
     */
    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

    /**
     * Diagnostic string representation including basic fields and the profile identifier.
     *
     * @return string containing the main state of the entity and {@code profileId}
     */
    @Override
    public String toString() {
        return "Check{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", description='" + description + '\''
                + ", enabled=" + enabled
                + ", runIntervalMin=" + runIntervalMin
                + ", nextRunAt=" + nextRunAt
                + ", type=" + type
                + ", profileId=" + HibernateEntityUtil.idOf(profile, Long.class)
                + '}';
    }
}
