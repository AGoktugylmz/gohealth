package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.response.auth.TokenResponse;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.RefreshTokenExpiredException;
import com.cosmosboard.gohealth.security.JwtTokenProvider;
import com.cosmosboard.gohealth.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final MessageSourceService messageSourceService;

    private final UserService userService;

    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Authenticate user.
     * @param email    String
     * @param password String
     * @return TokenResponse
     */
    public TokenResponse login(String email, String password) {

        User user = userService.findOneByEmail(email);
        if (user.getEmailActivatedAt() == null){

            String message = messageSourceService.get("email_not_activated");
            log.error(message);
            throw new BadRequestException(message);
        }

        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(email,
                password);

        Authentication authentication = authenticationManager.authenticate(authenticationToken);
        JwtUserDetails principal = jwtTokenProvider.getPrincipal(authentication);
        return generateTokens(principal.getId());
    }

    /**
     * Refresh refreshToken.
     * @param refreshToken String
     * @return TokenResponse
     */
    public TokenResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            log.error("Refresh refreshToken is expired.");
            throw new RefreshTokenExpiredException();
        }
        User user = jwtTokenProvider.getUserFromToken(refreshToken);
        jwtTokenProvider.markLogoutEventForToken(user.getId());
        return generateTokens(user.getId());
    }

    /**
     * Generate both access and refresh tokens
     *
     * @param id user identifier to set the subject for token and value for the expiring map
     * @return an object of TokenResponse
     */
    private TokenResponse generateTokens(String id) {
        String jwt = jwtTokenProvider.generateJwt(id);
        String refresh = jwtTokenProvider.generateRefresh(id);

        return TokenResponse.builder()
                .token(jwt)
                .refreshToken(refresh)
                .expiresIn(jwtTokenProvider.getJwtExpiresIn())
                .build();
    }
}
