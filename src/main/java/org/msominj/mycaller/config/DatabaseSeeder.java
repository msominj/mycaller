package org.msominj.mycaller.config;

import java.time.Instant;

import org.msominj.mycaller.caller.CallerIdentityEntity;
import org.msominj.mycaller.caller.CallerIdentityRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final CallerIdentityRepository callerIdentityRepository;

    public DatabaseSeeder(CallerIdentityRepository callerIdentityRepository) {
        this.callerIdentityRepository = callerIdentityRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedCallerIdentity("+27110000001", "Acme Support", "Acme Telecom", "Telecommunications", true);
        seedCallerIdentity("+27110000002", "City Pharmacy", "City Pharmacy", "Healthcare", true);
    }

    private void seedCallerIdentity(
            String phoneNumber,
            String callerName,
            String businessName,
            String businessCategory,
            boolean verifiedBusiness) {
        if (callerIdentityRepository.existsByPhoneNumber(phoneNumber)) {
            return;
        }
        callerIdentityRepository.save(new CallerIdentityEntity(
                phoneNumber,
                callerName,
                businessName,
                businessCategory,
                verifiedBusiness,
                Instant.now()));
    }
}
