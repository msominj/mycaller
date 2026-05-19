package org.msominj.mycaller.contacts;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contacts")
public class ContactContributionController {

    private final ContactContributionService contactContributionService;

    public ContactContributionController(ContactContributionService contactContributionService) {
        this.contactContributionService = contactContributionService;
    }

    @PutMapping("/consent")
    ConsentResponse updateConsent(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody ConsentRequest request) {
        return contactContributionService.updateContactContributionConsent(userId, request);
    }

    @PostMapping("/contributions")
    ContactContributionResponse contributeContacts(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody ContactContributionRequest request) {
        return contactContributionService.contributeContacts(userId, request);
    }

    @GetMapping("/summary")
    ContactContributionSummary summary(@RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId) {
        return contactContributionService.summary(userId);
    }
}
