package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Role;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.repository.RoleRepository;
import com.cosmosboard.gohealth.util.AppConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;

    private final MessageSourceService messageSourceService;

    public long count() {
        return roleRepository.count();
    }

    /**
     * Find by role name.
     *
     * @param name AppConstants.RoleEnum
     * @return Role
     */
    public Role findOneByName(AppConstants.RoleEnum name) {
        return roleRepository.findByName(name)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get("role_not_found")));
    }

    /**
     * Create role.
     *
     * @param role Role
     * @return Role
     */
    public Role create(Role role) {
        return roleRepository.save(role);
    }
}
