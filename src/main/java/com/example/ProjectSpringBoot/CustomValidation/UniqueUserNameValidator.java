package com.example.ProjectSpringBoot.CustomValidation;

import com.example.ProjectSpringBoot.Repository.UsersRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.mapping.Constraint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UniqueUserNameValidator implements ConstraintValidator<UniqueUserName, String> {

    @Autowired
    private UsersRepository usersRepository;

    @Override
    public boolean isValid(String userName, ConstraintValidatorContext context){
        return userName == null || usersRepository.findByUserName(userName).isEmpty();
    }
}
