package com.mitorsh.errorfreetext.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TaskTextValidatorTest {

    private final TextValidator textValidator = new TextValidator();

    @Test
    void shouldAcceptNull() {
        assertThat(textValidator.isValid(null, null)).isTrue();
    }

    @Test
    void shouldRejectTooShortText() {
        assertThat(textValidator.isValid("ab", null)).isFalse();
    }

    @Test
    void shouldRejectOnlyDigitsAndSymbols() {
        assertThat(textValidator.isValid("1234!!!", null)).isFalse();
    }

    @Test
    void shouldAcceptLettersWithDigitsAndSymbols() {
        assertThat(textValidator.isValid("Текст 123!!!", null)).isTrue();
    }
}

