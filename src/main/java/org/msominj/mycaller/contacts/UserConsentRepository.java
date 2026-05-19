package org.msominj.mycaller.contacts;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserConsentRepository extends JpaRepository<UserConsentEntity, Long> {

    Optional<UserConsentEntity> findByUserIdAndConsentType(String userId, ConsentType consentType);
}
