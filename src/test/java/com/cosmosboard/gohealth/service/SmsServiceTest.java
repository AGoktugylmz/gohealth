package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.factory.Factory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for SmsService")
public class SmsServiceTest {

    @Mock
    private User user;

    @InjectMocks
    private SmsService smsService;

    @BeforeEach
    void setUp() {
        when(user.getId()).thenReturn("user123");
        when(user.getGsm()).thenReturn("5551234567");
        when(user.getGsmActivationToken()).thenReturn(Factory.createGsmActivationToken());
    }

    @Nested
    @DisplayName("Test for sendUserGsmActivation scenarios")
    class SendUserGsmActivationTest {
        @Test
        void givenUser_whenSendUserGsmActivation_thenLogsArePrinted() {
            // When
            smsService.sendUserGsmActivation(user);

            // Then
            verify(user, times(1)).getId();
            verify(user, times(3)).getGsm();
            verify(user, times(1)).getGsmActivationToken();
        }
    }

}