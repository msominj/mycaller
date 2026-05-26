package org.msominj.mycaller.permissions;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "contact_permissions")
public class ContactPermissionEntity {

    public enum PermissionStatus {
        PENDING,
        GRANTED,
        DENIED,
        REVOKED
    }

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PermissionStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Column(length = 255)
    private String deviceId;

    protected ContactPermissionEntity() {
    }

    public ContactPermissionEntity(UUID id, UUID userId, String deviceId, Instant now) {
        this.id = id;
        this.userId = userId;
        this.deviceId = deviceId;
        this.status = PermissionStatus.PENDING;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public PermissionStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void grant(Instant now) {
        this.status = PermissionStatus.GRANTED;
        this.updatedAt = now;
    }

    public void deny(Instant now) {
        this.status = PermissionStatus.DENIED;
        this.updatedAt = now;
    }

    public void revoke(Instant now) {
        this.status = PermissionStatus.REVOKED;
        this.updatedAt = now;
    }
}
