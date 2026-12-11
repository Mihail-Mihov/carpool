package com.example.carpool.model.validator;

import com.example.carpool.model.binding.RegisterDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {


    @Override
    public void initialize(PasswordMatches constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object object, ConstraintValidatorContext context) {

        RegisterDTO user = (RegisterDTO) object;
        return user.getPassword().equals(user.getMatchingPassword());
    }

}
