package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.GsmActivationToken;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.exception.RegistrationTokenExpiredException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.repository.GsmActivationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Test for GsmActivationTokenServiceTest")
public class GsmActivationTokenServiceTest {
    @InjectMocks
    private GsmActivationTokenService gsmActivationTokenService;

    @Mock
    private MessageSourceService messageSourceService;

    @Mock
    private GsmActivationTokenRepository gsmActivationTokenRepository;

    @BeforeEach
    void setUp() {
        gsmActivationTokenService = new GsmActivationTokenService(gsmActivationTokenRepository, messageSourceService, 3600L);
    }

    @Nested
    @DisplayName("Test class for GsmActivationTokenService scenarios")
    class TokenExpiredTest {
        @Test
        void givenGsmActivationTokenRepositoryAndMessageSourceServiceAndExpiresIn_whenGsmActivationTokenService_thenNotExpired() {
            // Given
            GsmActivationToken token = Factory.createGsmActivationToken();
            token.setExpirationDate(new Date(System.currentTimeMillis() + 100000));

            // When
            boolean result = gsmActivationTokenService.isRegistrationTokenExpired(token);

            // Then
            assertFalse(result);
        }

        @Test
        void givenGsmActivationToken_thenIsRegistrationTokenExpired_thenExpired() {
            // Given
            GsmActivationToken token = new GsmActivationToken();
            token.setExpirationDate(new Date(System.currentTimeMillis() - 100000));

            // When
            boolean result = gsmActivationTokenService.isRegistrationTokenExpired(token);

            // Then
            assertTrue(result);
        }
    }

    @Nested
    @DisplayName("Test class for create scenarios")
    class CreateTest {
        @Test
        void givenUser_whenCreateWithOldToken_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            GsmActivationToken oldToken = Factory.createGsmActivationToken();

            when(gsmActivationTokenRepository.findByUserId(user.getId())).thenReturn(Optional.of(oldToken));
            when(gsmActivationTokenService.create(user)).thenReturn(oldToken);
            // When
            GsmActivationToken result = gsmActivationTokenService.create(user);

            // Then
            verify(gsmActivationTokenRepository, times(1)).save(oldToken);
            assertNotNull(result);
            assertEquals(oldToken.getToken(), result.getToken());
            assertEquals(oldToken.getExpirationDate(), result.getExpirationDate());
        }

        @Test
        void givenUser_whenCreateWithNewToken_thenAssertBody() {
            // Given
            User user = Factory.createUser();

            when(gsmActivationTokenRepository.findByUserId(user.getId())).thenReturn(Optional.empty());

            // When
            GsmActivationToken result = gsmActivationTokenService.create(user);

            // Then
            verify(gsmActivationTokenRepository, times(1)).save(any(GsmActivationToken.class));
            assertNotNull(result);
            assertNotNull(result.getToken());
            assertNotNull(result.getExpirationDate());
            assertEquals(user, result.getUser());
            assertEquals(user.getId(), result.getUser().getId());
        }
    }

    @Nested
    @DisplayName("Test class for getUserByUserIdAndToken scenarios")
    class GetUserByUserIdAndTokenTest {
        @Test
        void givenUserIdAndToken_whenGetUserByUserIdAndToken_thenThrowNotFoundException() {
            // Given
            String userId = "invalidUser";
            String token = "validToken";

            when(gsmActivationTokenRepository.findByTokenAndUserId(token, userId))
                    .thenReturn(Optional.empty());
            when(messageSourceService.get("activation_token_not_found")).thenReturn("Test");

            // When and Then
            NotFoundException exception = assertThrows(NotFoundException.class, () -> {
                gsmActivationTokenService.getUserByUserIdAndToken(userId, token);
            });
            assertEquals("Test", exception.getMessage());
            verify(gsmActivationTokenRepository, times(1)).findByTokenAndUserId(token, userId);
        }

        @Test
        void givenUserIdAndToken_whenGetUserByUserIdAndToken_thenThrowRegistrationTokenExpiredException() {
            // Given
            String userId = "sampleUserId";
            String token = "expiredToken";

            GsmActivationToken expiredToken = Factory.createGsmActivationToken();
            expiredToken.setExpirationDate(new Date(System.currentTimeMillis() - 10000));

            lenient().when(gsmActivationTokenRepository.findByTokenAndUserId(token, userId)).thenReturn(Optional.of(expiredToken));
            lenient().when(messageSourceService.get(anyString())).thenReturn("Token not found");


            // When / Then
            assertThrows(RegistrationTokenExpiredException.class, () -> {
                gsmActivationTokenService.getUserByUserIdAndToken(userId, token);
            });
        }

        @Test
        void givenUserIdAndToken_whenGetUserByUserIdAndToken_thenAssertBody() {
            // Given
            String userId = "sampleUserId";
            String token = "validToken";

            GsmActivationToken validToken = Factory.createGsmActivationToken();
            validToken.setExpirationDate(new Date(System.currentTimeMillis() + 10000));

            lenient().when(gsmActivationTokenRepository.findByTokenAndUserId(token, userId)).thenReturn(Optional.of(validToken));
            lenient().when(messageSourceService.get(anyString())).thenReturn("Token not found");

            // When
            User result = gsmActivationTokenService.getUserByUserIdAndToken(userId, token);

            // Then
            verify(gsmActivationTokenRepository, times(1)).findByTokenAndUserId(token, userId);
            verify(messageSourceService, never()).get(anyString());
        }
    }

    @Nested
    @DisplayName("Test class for deleteByUserId scenarios")
    class DeleteByUserIdTest {
        @Test
        void givenUserId_whenDeleteByUserId_thenAssertBody() {
            // Given
            String userId = "user123";

            // When
            gsmActivationTokenService.deleteByUserId(userId);

            // Then
            verify(gsmActivationTokenRepository, times(1)).deleteByUserId(userId);
        }
    }
}

