package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.common.contract.Identifiable;
import io.github.rxtcp.healthchecker.domain.CheckType;
import io.github.rxtcp.healthchecker.entity.support.HibernateEntityUtil;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import org.hibernate.Hibernate;

/**
 * Base profile for an integration check.
 *
 * <p>Mapped using {@link InheritanceType#JOINED} with discriminator column
 * {@code type_code} and a {@code 1:1} association with {@link Check}.</p>
 */
@Entity
@Table(
        name = "check_profile",
        uniqueConstraints = @UniqueConstraint(name = "uq_h_check_profile__check_id", columnNames = "check_id")
)
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type_code")
public abstract class AbstractCheckProfile implements Identifiable<Long> {

    /**
     * Profile identifier (primary key).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Owning check (mandatory, lazy-loaded).
     */
    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "check_id", nullable = false, foreignKey = @ForeignKey(name = "fk_h_check_profile__check"))
    private Check check;

    /**
     * Profile type, populated from the discriminator column.
     *
     * <p>This field is read-only from the JPA perspective.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type_code", insertable = false, updatable = false, nullable = false)
    private CheckType type;

    /**
     * Returns the identifier of this profile.
     *
     * @return profile identifier
     */
    @Override
    public Long id() {
        return id;
    }

    /**
     * Sets the identifier of this profile.
     *
     * @param id new identifier value
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the check that owns this profile.
     *
     * @return owning {@link Check}
     */
    public Check getCheck() {
        return check;
    }

    /**
     * Sets the check that owns this profile.
     *
     * @param check owning {@link Check}
     */
    public void setCheck(Check check) {
        this.check = check;
    }

    /**
     * Returns the type of this profile.
     *
     * @return profile type
     */
    public CheckType getType() {
        return type;
    }

    /**
     * Sets the type of this profile.
     *
     * <p>Normally this is managed by the JPA discriminator mapping.</p>
     *
     * @param type profile type
     */
    public void setType(CheckType type) {
        this.type = type;
    }

    /**
     * Equality based on identifier with Hibernate proxy awareness.
     *
     * <p>Two profiles are considered equal if:</p>
     * <ul>
     *   <li>their effective Hibernate classes are the same, and</li>
     *   <li>both have non-null identifiers that are equal.</li>
     * </ul>
     *
     * <p>Profiles without an identifier are never considered equal.</p>
     *
     * @param o object to compare with
     * @return {@code true} if both objects represent the same persisted profile; {@code false} otherwise
     */
    @Override
    public final boolean equals(Object o) {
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
    public final int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

    /**
     * Diagnostic string representation including the profile id, type, and owning check id.
     *
     * @return string containing the main state of this profile
     */
    @Override
    public String toString() {
        return HibernateEntityUtil.simpleClassName(this) +
                "{id=" + id()
                + ", type=" + getType()
                + ", checkId=" + HibernateEntityUtil.idOf(getCheck(), Long.class)
                + '}';
    }
}
