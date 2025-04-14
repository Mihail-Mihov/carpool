package com.example.carpool.service;

import com.example.carpool.model.binding.RegisterDTO;
import com.example.carpool.model.binding.UserDTO;
import com.example.carpool.model.entity.User;
import com.example.carpool.model.entity.UserRoles;

import java.util.List;
import java.util.Set;


public interface UserService {

    User registerNewUserAccount(RegisterDTO registerDTO);
    User findByUsername(String username);
    boolean emailExists(String email);
    User addRolesToUser(String email, Set<UserRoles> rolesToAdd);
}
