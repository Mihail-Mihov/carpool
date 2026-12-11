package com.example.carpool.service;

import com.example.carpool.model.binding.RegisterDTO;
import com.example.carpool.model.binding.UserDTO;
import com.example.carpool.model.entity.Role;
import com.example.carpool.model.entity.User;

import java.util.Set;


public interface UserService {

    User registerNewUserAccount(RegisterDTO registerDTO);
    User findByUsername(String username);
    boolean emailExists(String email);
    boolean usernameExists(String username);
    User addRolesToUser(String email, Set<Role> rolesToAdd);
    String getCurrentUser();
    String updateName(String name);
    void updateUserInfo(UserDTO user);
    UserDTO mapToUserDTO(User user);
    User findById(Long id);
    void saveUser(User user);


    boolean isFollowing(Long currentUserId, Long targetUserId);
    void toggleFollow(Long loggedInUserId, Long targetUserId);


}
