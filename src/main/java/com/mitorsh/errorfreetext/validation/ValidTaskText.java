package com.mitorsh.errorfreetext.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidTaskTextValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTaskText {
    String message() default "text must be at least 3 characters and contain letters";

    Class<?>[] groups() default {};  // ← ЭТО ОБЯЗАТЕЛЬНО!

    Class<? extends Payload>[] payload() default {};  // ← И ЭТО!
}

