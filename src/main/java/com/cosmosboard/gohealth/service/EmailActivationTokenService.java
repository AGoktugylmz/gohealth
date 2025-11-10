package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.EmailActivationToken;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.exception.RegistrationTokenExpiredException;
import com.cosmosboard.gohealth.repository.EmailActivationTokenRepository;
import com.cosmosboard.gohealth.util.RandomStringGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import static com.cosmosboard.gohealth.util.AppConstants.EMAIL_ACTIVATION_TOKEN_LENGTH;

@Service
public class EmailActivationTokenService {
    private final EmailActivationTokenRepository emailActivationTokenRepository;

    private final MessageSourceService messageSourceService;

    private final Long expiresIn;

    /**
     * Email activation token constructor.
     *
     * @param emailActivationTokenRepository EmailActivationTokenRepository
     * @param messageSourceService           MessageSourceService
     * @param expiresIn                      Long
     */
    public EmailActivationTokenService(
        EmailActivationTokenRepository emailActivationTokenRepository,
        MessageSourceService messageSourceService,
        @Value("${app.registration.email.token.expires-in}") Long expiresIn
    ) {
        this.emailActivationTokenRepository = emailActivationTokenRepository;
        this.messageSourceService = messageSourceService;
        this.expiresIn = expiresIn;
    }

    /**
     * Is registration token expired?
     *
     * @param token EmailActivationToken
     * @return boolean
     */
    public boolean isRegistrationTokenExpired(EmailActivationToken token) {
        return token.getExpirationDate().before(new Date());
    }

    /**
     * Create email activation token from user.
     *
     * @param user User
     * @return EmailActivationToken
     */
    public EmailActivationToken create(User user) {
        String newToken = new RandomStringGenerator(EMAIL_ACTIVATION_TOKEN_LENGTH).next();
        Date expirationDate = Date.from(Instant.now().plusSeconds(expiresIn));
        Optional<EmailActivationToken> oldToken = emailActivationTokenRepository.findByUserId(user.getId());
        EmailActivationToken emailActivationToken;

        if (oldToken.isPresent()) {
            emailActivationToken = oldToken.get();
            emailActivationToken.setToken(newToken);
            emailActivationToken.setExpirationDate(expirationDate);
        } else {
            emailActivationToken = EmailActivationToken.builder()
                .user(user)
                .token(newToken)
                .expirationDate(Date.from(Instant.now().plusSeconds(expiresIn)))
                .build();
        }

        emailActivationTokenRepository.save(emailActivationToken);

        return emailActivationToken;
    }

    /**
     * Get email activation token by token.
     *
     * @param token String
     * @return User
     */
    public User getUserByToken(String token) {
        EmailActivationToken emailActivationToken = emailActivationTokenRepository.findByToken(token)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("activation_token_not_found")));

        if (isRegistrationTokenExpired(emailActivationToken)) {
            throw new RegistrationTokenExpiredException();
        }

        return emailActivationToken.getUser();
    }

    /**
     * Delete email activation token by user ID.
     *
     * @param userId String
     */
    public void deleteByUserId(String userId) {
        emailActivationTokenRepository.deleteByUserId(userId);
    }
}
