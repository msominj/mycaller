package org.msominj.mycaller.caller;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CallerIdentityRepository extends JpaRepository<CallerIdentityEntity, Long> {

    Optional<CallerIdentityEntity> findByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);
}
