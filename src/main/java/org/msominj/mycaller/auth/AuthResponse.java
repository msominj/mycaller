package org.msominj.mycaller.auth;

public record AuthResponse(String userId, String phoneNumber, String deviceId, String token) {
}
