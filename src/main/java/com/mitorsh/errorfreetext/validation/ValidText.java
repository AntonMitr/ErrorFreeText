package com.mitorsh.errorfreetext.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = TextValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidText {
    String message() default "text must be at least 3 characters and contain letters";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

