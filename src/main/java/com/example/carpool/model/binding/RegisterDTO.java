package com.example.carpool.model.binding;

import com.example.carpool.model.validator.PasswordMatches;
import com.example.carpool.model.validator.ValidEmail;
import jakarta.validation.constraints.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@PasswordMatches
public class RegisterDTO {

    @NotBlank
    @Size(min = 6, message = "Потребителското име трябва да е поне 6 символа")
    private String username;
    @NotBlank
    @ValidEmail
    private String email;
    @NotBlank(message = "Паролата е задължителна")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
            message = "Паролата трябва да съдържа поне 8 символа, буква и цифра")
    private String password;
    @NotBlank(message = "Полето е задължително")
    private String matchingPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMatchingPassword() {
        return matchingPassword;
    }

    public void setMatchingPassword(String matchingPassword) {
        this.matchingPassword = matchingPassword;
    }
}
