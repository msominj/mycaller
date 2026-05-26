package org.msominj.mycaller.reporting;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "spam_reports")
public class SpamReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40, columnDefinition = "varchar(40)")
    private SpamCategory category;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private Instant reportedAt;

    protected SpamReportEntity() {
    }

    public SpamReportEntity(String phoneNumber, SpamCategory category, String notes, Instant reportedAt) {
        this.phoneNumber = phoneNumber;
        this.category = category;
        this.notes = notes;
        this.reportedAt = reportedAt;
    }
}
