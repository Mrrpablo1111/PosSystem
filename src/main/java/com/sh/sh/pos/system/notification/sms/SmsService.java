package com.sh.sh.pos.system.notification.sms;

public interface SmsService {
    void sendOtp(String phone, String otp);
}
