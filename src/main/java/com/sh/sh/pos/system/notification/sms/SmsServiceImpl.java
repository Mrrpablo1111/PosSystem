package com.sh.sh.pos.system.notification.sms;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service 
public class SmsServiceImpl implements SmsService {

    @Override
    public void sendOtp(String phone, String otp) {
        /*
         * * DEVELOPMENT ONLY * * Later replace this with: * Twilio * Vonage * another
         * SMS provider
         */ log.info("SMS OTP → phone={} otp={}", phone, otp);
    }

}
