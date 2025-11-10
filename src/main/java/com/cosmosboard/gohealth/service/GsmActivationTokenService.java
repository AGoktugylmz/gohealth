package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.GsmActivationToken;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.exception.RegistrationTokenExpiredException;
import com.cosmosboard.gohealth.repository.GsmActivationTokenRepository;
import com.cosmosboard.gohealth.util.RandomStringGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import static com.cosmosboard.gohealth.util.AppConstants.GSM_ACTIVATION_TOKEN_LENGTH;

@Service
public class GsmActivationTokenService {
    private final GsmActivationTokenRepository gsmActivationTokenRepository;

    private final MessageSourceService messageSourceService;

    private final Long expiresIn;

    /**
     * Gsm activation token constructor.
     *
     * @param gsmActivationTokenRepository GsmActivationTokenRepository
     * @param messageSourceService         MessageSourceService
     * @param expiresIn                    Long
     */
    public GsmActivationTokenService(
        GsmActivationTokenRepository gsmActivationTokenRepository,
        MessageSourceService messageSourceService,
        @Value("${app.registration.gsm.token.expires-in}") Long expiresIn
    ) {
        this.gsmActivationTokenRepository = gsmActivationTokenRepository;
        this.messageSourceService = messageSourceService;
        this.expiresIn = expiresIn;
    }

    /**
     * Is registration token expired?
     *
     * @param token GsmActivationToken
     * @return boolean
     */
    public boolean isRegistrationTokenExpired(GsmActivationToken token) {
        return token.getExpirationDate().before(new Date());
    }

    /**
     * Create gsm activation token from user.
     *
     * @param user User
     * @return GsmActivationToken
     */
    public GsmActivationToken create(User user) {
        String newToken = new RandomStringGenerator(GSM_ACTIVATION_TOKEN_LENGTH, true).next();
        Date expirationDate = Date.from(Instant.now().plusSeconds(expiresIn));
        Optional<GsmActivationToken> oldToken = gsmActivationTokenRepository.findByUserId(user.getId());
        GsmActivationToken gsmActivationToken;

        if (oldToken.isPresent()) {
            gsmActivationToken = oldToken.get();
            gsmActivationToken.setToken(newToken);
            gsmActivationToken.setExpirationDate(expirationDate);
        } else {
            gsmActivationToken = GsmActivationToken.builder()
                .user(user)
                .token(newToken)
                .expirationDate(Date.from(Instant.now().plusSeconds(expiresIn)))
                .build();
        }

        gsmActivationTokenRepository.save(gsmActivationToken);

        return gsmActivationToken;
    }

    /**
     * Find by token from user ID and token.
     *
     * @param userId String
     * @param token  String
     * @return User
     */
    public User getUserByUserIdAndToken(String userId, String token) {
        GsmActivationToken gsmActivationToken = gsmActivationTokenRepository.findByTokenAndUserId(token, userId)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("activation_token_not_found")));

        if (isRegistrationTokenExpired(gsmActivationToken)) {
            throw new RegistrationTokenExpiredException();
        }

        return gsmActivationToken.getUser();
    }

    /**
     * Delete gsm activation token by user ID.
     *
     * @param userId String
     */
    public void deleteByUserId(String userId) {
        gsmActivationTokenRepository.deleteByUserId(userId);
    }
}
