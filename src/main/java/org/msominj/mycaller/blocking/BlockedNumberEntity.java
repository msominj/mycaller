package org.msominj.mycaller.blocking;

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
        name = "blocked_numbers",
        uniqueConstraints = @UniqueConstraint(name = "uk_blocked_numbers_user_phone", columnNames = {"user_id", "phone_number"}))
public class BlockedNumberEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 80)
    private String userId;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(nullable = false)
    private Instant blockedAt;

    protected BlockedNumberEntity() {
    }

    public BlockedNumberEntity(String userId, String phoneNumber, Instant blockedAt) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.blockedAt = blockedAt;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Instant getBlockedAt() {
        return blockedAt;
    }
}
