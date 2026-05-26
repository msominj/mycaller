package org.msominj.mycaller.blocking;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "block_unblock_audit")
public class BlockUnblockAuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String userId;

    @Column(nullable = false, length = 20)
    private String phoneNumber;

    @Column(nullable = false)
    private boolean blocked; // true=block, false=unblock

    @Column(nullable = false)
    private Instant eventAt;

    @Column(length = 255)
    private String reason;

    public BlockUnblockAuditEntity() {}

    public BlockUnblockAuditEntity(String userId, String phoneNumber, boolean blocked, Instant eventAt, String reason) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.blocked = blocked;
        this.eventAt = eventAt;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean isBlocked() { return blocked; }
    public Instant getEventAt() { return eventAt; }
    public String getReason() { return reason; }
}
