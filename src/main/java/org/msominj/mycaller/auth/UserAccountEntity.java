package org.msominj.mycaller.auth;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "user_accounts")
public class UserAccountEntity {

    public enum Status {
        ACTIVE,
        UNSUBSCRIBED
    }

    @Id
    private UUID id;


    @Column(nullable = false, unique = true, length = 160)
    private String phoneNumber;

    @Column(nullable = false, length = 120)
    private String deviceId;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Column(nullable = false, length = 120, columnDefinition = "varchar(120) default ''")
    private String name = "";

    @Column(nullable = false, length = 120, columnDefinition = "varchar(120) default ''")
    private String email = "";

    @Column(nullable = false, length = 255, columnDefinition = "varchar(255) default ''")
    private String avatar = "";

    @Column(nullable = false, length = 30, columnDefinition = "varchar(30) default 'PHONE'")
    private String authProvider = "PHONE";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20) default 'ACTIVE'")
    private Status status = Status.ACTIVE;

    protected UserAccountEntity() {
    }

    public UserAccountEntity(UUID id, String phoneNumber, String deviceId, Instant now) {
        this.id = id;
        this.phoneNumber = phoneNumber;
        this.deviceId = deviceId;
        this.createdAt = now;
        this.updatedAt = now;
        this.status = Status.ACTIVE;
    }

    public void updateProfile(String name, String email, String avatar) {
        this.name = name;
        this.email = email;
        this.avatar = avatar;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getDeviceId() {
        return deviceId;
    }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getAvatar() { return avatar; }
    public String getAuthProvider() { return authProvider; }

    public Status getStatus() {
        return status;
    }

    public void linkDevice(String deviceId, Instant now) {
        this.deviceId = deviceId;
        this.updatedAt = now;
    }

    public void markAuthProvider(String authProvider, Instant now) {
        this.authProvider = authProvider;
        this.updatedAt = now;
    }

    public void unsubscribe(Instant now) {
        this.status = Status.UNSUBSCRIBED;
        this.updatedAt = now;
    }

    public void resubscribe(Instant now) {
        this.status = Status.ACTIVE;
        this.updatedAt = now;
    }
}
