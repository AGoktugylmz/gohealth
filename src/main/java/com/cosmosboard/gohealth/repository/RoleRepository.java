package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.Role;
import com.cosmosboard.gohealth.util.AppConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, String> {
    Optional<Role> findByName(AppConstants.RoleEnum name);
}
