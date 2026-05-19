package org.msominj.mycaller.contacts;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "user_consents",
        uniqueConstraints = @UniqueConstraint(name = "uk_user_consents_user_type", columnNames = {"user_id", "consent_type"}))
public class UserConsentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 80)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "consent_type", nullable = false, length = 60)
    private ConsentType consentType;

    @Column(nullable = false)
    private boolean granted;

    @Column(nullable = false)
    private Instant updatedAt;

    protected UserConsentEntity() {
    }

    public UserConsentEntity(String userId, ConsentType consentType, boolean granted, Instant updatedAt) {
        this.userId = userId;
        this.consentType = consentType;
        this.granted = granted;
        this.updatedAt = updatedAt;
    }

    public boolean isGranted() {
        return granted;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void update(boolean granted, Instant updatedAt) {
        this.granted = granted;
        this.updatedAt = updatedAt;
    }
}
