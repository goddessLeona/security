package com.example.ProjectSpringBoot.CustomValidation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class OnlyLettersValidator implements ConstraintValidator<OnlyText, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context){

        if(value == null || value.trim().isEmpty())return true;

        return value.matches("^[a-zA-ZåäöÅÄÖ\\s]+$");//only text
    }

}
