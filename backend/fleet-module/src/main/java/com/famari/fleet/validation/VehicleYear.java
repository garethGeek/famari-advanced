package com.famari.fleet.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Vehicle model year between 1900 and next year (PHP: integer|min:1900|max:date('Y') + 1).
 * Null values are accepted; combine with @NotNull when required.
 */
@Documented
@Constraint(validatedBy = VehicleYearValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface VehicleYear {

    String message() default "The year must be between 1900 and next year";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
