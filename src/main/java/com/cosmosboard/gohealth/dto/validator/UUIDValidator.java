package com.cosmosboard.gohealth.dto.validator;

import com.cosmosboard.gohealth.dto.annotation.UUID;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UUIDValidator implements ConstraintValidator<UUID, String> {

    @Override
    public boolean isValid(String userID, ConstraintValidatorContext constraintValidatorContext) {
        if (userID != null && !userID.isEmpty()) {
            try {
                java.util.UUID.fromString(userID);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return true;
    }
}