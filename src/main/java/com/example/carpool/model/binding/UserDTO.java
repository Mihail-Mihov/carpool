package com.example.carpool.model.binding;


import com.example.carpool.model.validator.PasswordMatches;
import com.example.carpool.model.validator.ValidEmail;
import jakarta.validation.constraints.*;
import lombok.*;


@Builder
@NoArgsConstructor
@AllArgsConstructor
@PasswordMatches
public class UserDTO {

    @NotNull
    @NotEmpty
    @Setter
    private String username;

    @Setter
    @NotNull
    @NotEmpty
    @ValidEmail
    private String email;

    @Setter
    @NotNull
    @NotEmpty
    private String password;
    @Setter
    @NotNull
    @NotEmpty
    private String matchingPassword;



    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getMatchingPassword() {
        return matchingPassword;
    }

}
