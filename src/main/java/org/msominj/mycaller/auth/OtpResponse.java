package org.msominj.mycaller.auth;

public record OtpResponse(String phoneNumber, String deliveryStatus, String devOtp) {
}
