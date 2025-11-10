package com.cosmosboard.gohealth.entity.specification.criteria;

import com.cosmosboard.gohealth.util.AppConstants;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public final class UserCriteria {
    private List<AppConstants.RoleEnum> roles;

    private List<AppConstants.GenderEnum> genders;

    private Boolean isAvatar;

    private LocalDate birthDateStart;

    private LocalDate birthDateEnd;

    private LocalDateTime createdAtStart;

    private LocalDateTime createdAtEnd;

    private Boolean isEmailActivated;

    private Boolean isBlocked;

    private String q;
}