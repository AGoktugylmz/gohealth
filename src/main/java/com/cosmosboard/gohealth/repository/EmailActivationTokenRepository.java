package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.EmailActivationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import javax.transaction.Transactional;
import java.util.Optional;

@Transactional
public interface EmailActivationTokenRepository extends JpaRepository<EmailActivationToken, String> {
    Optional<EmailActivationToken> findByUserId(String userId);

    Optional<EmailActivationToken> findByToken(String token);

    @Modifying
    @Query("DELETE FROM EmailActivationToken rt WHERE rt.user.id = ?1")
    void deleteByUserId(String userId);
}
