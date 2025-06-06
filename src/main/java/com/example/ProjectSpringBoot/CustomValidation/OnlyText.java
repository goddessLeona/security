package com.example.ProjectSpringBoot.CustomValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = OnlyLettersValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface OnlyText {

    String message() default "Field must contain only letters";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
