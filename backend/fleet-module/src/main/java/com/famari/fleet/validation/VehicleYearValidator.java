package com.famari.fleet.validation;

import com.famari.common.util.DateUtil;
import com.famari.fleet.constants.FleetConstants;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VehicleYearValidator implements ConstraintValidator<VehicleYear, Integer> {

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        int maxYear = DateUtil.today().getYear() + 1;
        if (value >= FleetConstants.MIN_VEHICLE_YEAR && value <= maxYear) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                        "The year must be between " + FleetConstants.MIN_VEHICLE_YEAR + " and " + maxYear)
                .addConstraintViolation();
        return false;
    }
}
