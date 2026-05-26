package org.msominj.mycaller.auth;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccountEntity, UUID> {

    Optional<UserAccountEntity> findByPhoneNumber(String phoneNumber);

    Optional<UserAccountEntity> findByEmail(String email);
}
