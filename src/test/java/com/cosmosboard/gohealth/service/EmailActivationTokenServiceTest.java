package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.EmailActivationToken;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.exception.RegistrationTokenExpiredException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.repository.EmailActivationTokenRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Test for EmailActivationTokenService")
public class EmailActivationTokenServiceTest {
    @InjectMocks
    EmailActivationTokenService emailActivationTokenService;

    @Mock
    private EmailActivationTokenRepository emailActivationTokenRepository;

    @Mock
    private MessageSourceService messageSourceService;

    @Nested
    @DisplayName("Test scenario for isRegistrationTokenExpired")
    class IsRegistrationTokenExpired{
        @Test
        void givenToken_whenIsRegistrationTokenExpired_thenTrueAssertBody() {
            // given
            EmailActivationToken expiredToken = Factory.createEmailActivationToken();
            expiredToken.setExpirationDate(new Date(System.currentTimeMillis() - 1000));


            // when
            boolean result = emailActivationTokenService.isRegistrationTokenExpired(expiredToken);

            // then
            assertTrue(result);
        }

        @Test
        void givenToken_whenIsRegistrationTokenExpired_thenFalseAssertBody() {
            // given
            EmailActivationToken notExpiredToken = Factory.createEmailActivationToken();
            notExpiredToken.setExpirationDate(new Date(System.currentTimeMillis() + 1000));


            // when
            boolean result = emailActivationTokenService.isRegistrationTokenExpired(notExpiredToken);

            // then
            assertFalse(result);
        }

    }

    @Nested
    @DisplayName("Test scenario for create")
    class Create{
        @Test
        void givenUser_whenCreate_thenEmailActivationToken() {
            // Given
            User user = Factory.createUser();
            user.setId("1");
            Long expiresIn = 3600L;

            EmailActivationTokenService emailActivationTokenService = new EmailActivationTokenService(
                    emailActivationTokenRepository, messageSourceService, expiresIn);

            when(emailActivationTokenRepository.findByUserId(user.getId())).thenReturn(Optional.empty());

            // Given
            EmailActivationToken result = emailActivationTokenService.create(user);

            // Then
            verify(emailActivationTokenRepository).findByUserId(user.getId());
            verify(emailActivationTokenRepository).save(result);

            assertNotNull(result);
            assertEquals(user, result.getUser());
            assertNotNull(result.getToken());
            assertNotNull(result.getExpirationDate());
            assertTrue(result.getExpirationDate().after(Date.from(Instant.now())));
        }

        @Test
        void givenUser_whenCreate_thenUpdateEmailActivationToken() {
            // Given
            User user = Factory.createUser();
            user.setId("1L");

            EmailActivationToken existingToken = Factory.createEmailActivationToken();
            existingToken.setUser(user);
            existingToken.setToken("oldToken");
            existingToken.setExpirationDate(Date.from(Instant.now().plusSeconds(3600)));
            Long expiresIn = 3600L;

            EmailActivationTokenService emailActivationTokenService = new EmailActivationTokenService(
                    emailActivationTokenRepository, messageSourceService, expiresIn);

            when(emailActivationTokenRepository.findByUserId(user.getId())).thenReturn(Optional.of(existingToken));

            // When
            EmailActivationToken result = emailActivationTokenService.create(user);

            // Then
            verify(emailActivationTokenRepository).findByUserId(user.getId());
            verify(emailActivationTokenRepository).save(result);


            assertNotNull(result);
            assertEquals(user, result.getUser());
            assertNotEquals("oldToken", result.getToken());
            assertNotNull(result.getExpirationDate());
            assertTrue(result.getExpirationDate().after(Date.from(Instant.now())));
        }

    }

    @Nested
    @DisplayName("Test scenario for getUserByToken")
    class GetUserByToken{
        @Test
        void givenToken_thenGetUserByToken_thenNotFoundException(){
            // Given
            String token = "invalidToken";

            when(emailActivationTokenRepository.findByToken(token)).thenReturn(Optional.empty());

            // When and Then
            assertThrows(NotFoundException.class, () -> emailActivationTokenService.getUserByToken(token));
            verify(emailActivationTokenRepository).findByToken(token);
        }

        @Test
        void givenToken_thenGetUserByToken_thenRegistrationTokenExpiredException(){
            // Given
            String token = "expiredToken";
            User user = Factory.createUser();


            EmailActivationToken expiredToken = Factory.createEmailActivationToken();
            expiredToken.setUser(user);
            expiredToken.setExpirationDate(Date.from(Instant.now().minusSeconds(3600)));
            when(emailActivationTokenRepository.findByToken(token)).thenReturn(Optional.of(expiredToken));

            // When and Then
            assertThrows(RegistrationTokenExpiredException.class, () -> emailActivationTokenService.getUserByToken(token));

            verify(emailActivationTokenRepository).findByToken(token);
        }


        @Test
        void givenToken_thenGetUserByToken_thenAssertBody(){

            // Given
            String token = "validToken";
            User user = Factory.createUser();

            EmailActivationToken emailActivationToken = Factory.createEmailActivationToken();
            emailActivationToken.setUser(user);
            // Geçerli bir zaman sınırı belirleyin
            emailActivationToken.setExpirationDate(Date.from(Instant.now().plusSeconds(3600)));
            when(emailActivationTokenRepository.findByToken(token)).thenReturn(Optional.of(emailActivationToken));

            // When
            User result = emailActivationTokenService.getUserByToken(token);

            // Then
            assertNotNull(result);
            assertEquals(user, result);

            verify(emailActivationTokenRepository).findByToken(token);

        }

    }
    @Nested
    @DisplayName("Test scenario for deleteByUserId")
    class DeleteByUserId{
        @Test
        void givenUserId_whenDeleteByUserId_thenAssertBody() {
            // Given
            String userId = "123";
            // When
            emailActivationTokenService.deleteByUserId(userId);

            // Then
            verify(emailActivationTokenRepository).deleteByUserId(userId);
        }
    }

}

