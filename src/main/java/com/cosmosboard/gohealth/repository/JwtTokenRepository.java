package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.JwtToken;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface JwtTokenRepository extends CrudRepository<JwtToken, String> {
    List<JwtToken> findAllByUserId(String userId);
}