package com.mitorsh.errorfreetext.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidTaskTextValidator implements ConstraintValidator<ValidTaskText, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        var trimmed = value.trim();
        if (trimmed.length() < 3) {
            return false;
        }

        boolean hasLetter = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (Character.isLetter(ch)) {
                hasLetter = true;
                break;
            }
        }

        return hasLetter;
    }
}

