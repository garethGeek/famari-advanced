package com.famari.hr.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** IPv4 or IPv6 literal (PHP validation rule "ip"). Null/blank values are left to @NotBlank. */
@Documented
@Constraint(validatedBy = IpAddressValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface IpAddress {

    String message() default "The IP address must be a valid IP address";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
