package com.example.carpool.model.binding;


import com.example.carpool.model.entity.User;
import com.example.carpool.model.validator.PasswordMatches;
import com.example.carpool.model.validator.ValidEmail;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Set;


@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@PasswordMatches
public class UserDTO {

    private Long id;
    @NotBlank
    @ValidEmail
    private String email;
    @NotBlank
    private String password;
    @NotBlank
    private String matchingPassword;
    private String username;
    private String facebookLink;
    private String instagramLink;
    private String homeTown;
    private Integer phoneNumber;
    private String firstName;
    private String lastName;
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] profileImage;
    private String carBrand;
    private String carModel;
    private Integer carYear;
    private Set<User> following;
    private Set<User> followers;

}
