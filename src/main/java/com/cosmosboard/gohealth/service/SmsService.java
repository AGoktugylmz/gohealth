package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {
    private final String from;

    public SmsService(@Value("${app.sms-from}") String from) {
        this.from = from;
    }

    public void sendUserGsmActivation(User user) {
        log.info(String.format("[SmsService] Sending GSM activation: %s - %s", from, user.getGsm()));
        log.info(String.format("[SmsService] Sending GSM activation token: %s - %s - %s", user.getId(), user.getGsm(),
            user.getGsmActivationToken()
            .getToken()));
        // TODO: SMS provider integration
        log.info(String.format("[SmsService] Sent GSM activation: %s - %s", from, user.getGsm()));
    }
}
