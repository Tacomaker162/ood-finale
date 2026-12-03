package com.mckl.roastcraft.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base entity providing shared surrogate identity, audit timestamps,
 * and consistent JPA entity equality semantics across all domain models.
 */
@MappedSuperclass
public abstract class BaseEntity {

    /** Surrogate auto-incremented primary key shared by all entities. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Timestamp recorded once when the entity is first persisted; never updated afterward. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp automatically refreshed whenever the entity is created or updated. */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * JPA lifecycle callback executed before initial SQL INSERT to initialize audit timestamps.
     */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * JPA lifecycle callback executed before SQL UPDATE to refresh {@code updatedAt}.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Polymorphic display label for UI summaries, logging, and error messages.
     */
    public abstract String getDisplayLabel();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Compares entities using persisted database ID when non-null so transient instances
     * do not falsely collide while attached/detached Hibernate entities remain consistent.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        // Transient entities (id == null) are only equal by reference identity
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Returns a constant class-based hash code so hash-based collections remain stable
     * before and after JPA assigns a generated primary key ID.
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
