package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.GsmActivationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import javax.transaction.Transactional;
import java.util.Optional;

@Transactional
public interface GsmActivationTokenRepository extends JpaRepository<GsmActivationToken, String> {
    Optional<GsmActivationToken> findByUserId(String userId);

    Optional<GsmActivationToken> findByTokenAndUserId(String token, String userId);

    @Modifying
    @Query("DELETE FROM GsmActivationToken rt WHERE rt.user.id = ?1")
    void deleteByUserId(String userId);
}
