package org.msominj.mycaller.contacts;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactContributionRepository extends JpaRepository<ContactContributionEntity, Long> {

    Optional<ContactContributionEntity> findByUserIdAndPhoneHash(String userId, String phoneHash);

    long countByUserId(String userId);
}
