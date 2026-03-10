package com.mitorsh.errorfreetext.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ValidTaskTextValidatorTest {

    private final ValidTaskTextValidator validator = new ValidTaskTextValidator();

    @Test
    void acceptsNull() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @Test
    void rejectsTooShort() {
        assertThat(validator.isValid("ab", null)).isFalse();
    }

    @Test
    void rejectsOnlyDigitsAndSymbols() {
        assertThat(validator.isValid("1234!!!", null)).isFalse();
    }

    @Test
    void acceptsLettersWithDigitsAndSymbols() {
        assertThat(validator.isValid("Текст 123!!!", null)).isTrue();
    }
}

