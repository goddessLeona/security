package com.example.ProjectSpringBoot.CustomValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = UniqueUserNameValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueUserName {

        String message() default "UserName is already registered";
        Class<?>[]groups() default {};
        Class<? extends Payload> [] payload() default {};

}
