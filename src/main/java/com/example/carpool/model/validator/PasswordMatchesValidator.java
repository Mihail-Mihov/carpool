package com.example.carpool.model.validator;

import com.example.carpool.model.binding.UserDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {


    @Override
    public void initialize(PasswordMatches constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object object, ConstraintValidatorContext context) {

        UserDTO user = (UserDTO) object;
        return user.getPassword().equals(user.getMatchingPassword());
    }

}
