package org.msominj.mycaller.contacts;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactContributionService {

    private final UserConsentRepository userConsentRepository;
    private final ContactContributionRepository contactContributionRepository;

    public ContactContributionService(
            UserConsentRepository userConsentRepository,
            ContactContributionRepository contactContributionRepository) {
        this.userConsentRepository = userConsentRepository;
        this.contactContributionRepository = contactContributionRepository;
    }

    @Transactional
    public ConsentResponse updateContactContributionConsent(String userId, ConsentRequest request) {
        Instant now = Instant.now();
        UserConsentEntity consent = userConsentRepository
                .findByUserIdAndConsentType(userId, ConsentType.CONTACT_CONTRIBUTION)
                .orElseGet(() -> new UserConsentEntity(userId, ConsentType.CONTACT_CONTRIBUTION, false, now));
        consent.update(request.granted(), now);
        UserConsentEntity savedConsent = userConsentRepository.save(consent);
        return new ConsentResponse(userId, ConsentType.CONTACT_CONTRIBUTION, savedConsent.isGranted(), savedConsent.getUpdatedAt());
    }

    @Transactional
    public ContactContributionResponse contributeContacts(String userId, ContactContributionRequest request) {
        if (!hasContactContributionConsent(userId)) {
            throw new IllegalArgumentException("Contact contribution consent is required");
        }

        Instant now = Instant.now();
        for (ContactContributionItem contact : request.contacts()) {
            String phoneHash = contact.phoneHash().toLowerCase();
            ContactContributionEntity contribution = contactContributionRepository
                    .findByUserIdAndPhoneHash(userId, phoneHash)
                    .orElseGet(() -> new ContactContributionEntity(userId, phoneHash, contact.label(), now));
            contribution.updateLabel(contact.label(), now);
            contactContributionRepository.save(contribution);
        }

        return new ContactContributionResponse(userId, request.contacts().size(), contactContributionRepository.countByUserId(userId));
    }

    @Transactional(readOnly = true)
    public ContactContributionSummary summary(String userId) {
        return new ContactContributionSummary(
                userId,
                hasContactContributionConsent(userId),
                contactContributionRepository.countByUserId(userId));
    }

    private boolean hasContactContributionConsent(String userId) {
        return userConsentRepository.findByUserIdAndConsentType(userId, ConsentType.CONTACT_CONTRIBUTION)
                .map(UserConsentEntity::isGranted)
                .orElse(false);
    }
}
