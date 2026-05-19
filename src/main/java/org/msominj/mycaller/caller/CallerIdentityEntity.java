package org.msominj.mycaller.caller;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "caller_identities")
public class CallerIdentityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @Column(nullable = false, length = 160)
    private String callerName;

    @Column(length = 160)
    private String businessName;

    @Column(length = 80)
    private String businessCategory;

    @Column(nullable = false)
    private boolean verifiedBusiness;

    @Column(nullable = false)
    private Instant createdAt;

    protected CallerIdentityEntity() {
    }

    public CallerIdentityEntity(
            String phoneNumber,
            String callerName,
            String businessName,
            String businessCategory,
            boolean verifiedBusiness,
            Instant createdAt) {
        this.phoneNumber = phoneNumber;
        this.callerName = callerName;
        this.businessName = businessName;
        this.businessCategory = businessCategory;
        this.verifiedBusiness = verifiedBusiness;
        this.createdAt = createdAt;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCallerName() {
        return callerName;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getBusinessCategory() {
        return businessCategory;
    }

    public boolean isVerifiedBusiness() {
        return verifiedBusiness;
    }
}
