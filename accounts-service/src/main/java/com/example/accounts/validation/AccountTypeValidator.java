package com.example.accounts.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class AccountTypeValidator implements ConstraintValidator<ValidAccountType, String> {
    private static final List<String> VALID_TYPES = List.of("SAVINGS", "CHECKING");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value != null && VALID_TYPES.contains(value.toUpperCase());
    }
}
