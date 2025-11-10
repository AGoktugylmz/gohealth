package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.PasswordResetToken;
import org.springframework.data.repository.CrudRepository;

public interface PasswordResetTokenRepository extends CrudRepository<PasswordResetToken, String> {
    PasswordResetToken findByToken(String token);

    PasswordResetToken findByUserId(String userId);
}
