package org.msominj.mycaller.auth;

public record AuthResponse(
        String userId,
        String phoneNumber,
        String deviceId,
        String token,
        String status,
        String name,
        String email,
        String avatar,
        String authProvider) {

    public AuthResponse(String userId, String phoneNumber, String deviceId, String token, String status) {
        this(userId, phoneNumber, deviceId, token, status, "", "", "", "PHONE");
    }
}
