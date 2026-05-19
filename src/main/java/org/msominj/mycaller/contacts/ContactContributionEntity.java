package org.msominj.mycaller.contacts;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "contact_contributions",
        uniqueConstraints = @UniqueConstraint(name = "uk_contact_contributions_user_hash", columnNames = {"user_id", "phone_hash"}))
public class ContactContributionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 80)
    private String userId;

    @Column(name = "phone_hash", nullable = false, length = 64)
    private String phoneHash;

    @Column(nullable = false, length = 160)
    private String label;

    @Column(nullable = false)
    private Instant contributedAt;

    protected ContactContributionEntity() {
    }

    public ContactContributionEntity(String userId, String phoneHash, String label, Instant contributedAt) {
        this.userId = userId;
        this.phoneHash = phoneHash;
        this.label = label;
        this.contributedAt = contributedAt;
    }

    public void updateLabel(String label, Instant contributedAt) {
        this.label = label;
        this.contributedAt = contributedAt;
    }
}
