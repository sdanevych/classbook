package com.studyapps.classbook.annotation;

import com.studyapps.classbook.utils.validator.RoleValidator;
import jakarta.validation.Constraint;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = RoleValidator.class)
@Target({ ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface RoleConstraint {

    String message() default "Invalid role, must be one of the allowed values";

    String[] allowedRoles();
}
