package org.msominj.mycaller.reporting;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "call_logs")
public class CallLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String phoneNumber;

    @Column(length = 200)
    private String callerName;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(length = 20)
    private String direction;

    @Column(length = 120)
    private String source;

    @Column(length = 20)
    private String userPhone;

    protected CallLogEntity() {
    }

    public CallLogEntity(String phoneNumber, String callerName, Instant timestamp, String direction, String source, String userPhone) {
        this.phoneNumber = phoneNumber;
        this.callerName = callerName;
        this.timestamp = timestamp;
        this.direction = direction;
        this.source = source;
        this.userPhone = userPhone;
    }

    public Long getId() { return id; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getCallerName() { return callerName; }
    public Instant getTimestamp() { return timestamp; }
    public String getDirection() { return direction; }
    public String getSource() { return source; }
    public String getUserPhone() { return userPhone; }
}
