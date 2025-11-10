package com.cosmosboard.gohealth.exception;

public class RefreshTokenExpiredException extends BadRequestException {
    public RefreshTokenExpiredException() {
        super("Refresh token is expired!");
    }

    public RefreshTokenExpiredException(String message) {
        super(message);
    }
}
