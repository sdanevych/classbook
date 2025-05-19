package com.studyapps.classbook.utils.validator;

import com.studyapps.classbook.annotation.RoleConstraint;
import com.studyapps.classbook.model.User;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

public class RoleValidator implements ConstraintValidator<RoleConstraint, User.Role> {
    private String[] allowedRoles;

    @Override
    public void initialize(RoleConstraint constraintAnnotation) {
        this.allowedRoles = constraintAnnotation.allowedRoles();
    }

    @Override
    public boolean isValid(User.Role value, ConstraintValidatorContext context) {
        return value != null &&
                Arrays.stream(allowedRoles)
                        .anyMatch(role -> role.equalsIgnoreCase(value.name()));
    }
}
