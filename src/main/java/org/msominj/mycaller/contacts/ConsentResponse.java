package org.msominj.mycaller.contacts;

import java.time.Instant;

public record ConsentResponse(String userId, ConsentType consentType, boolean granted, Instant updatedAt) {
}
