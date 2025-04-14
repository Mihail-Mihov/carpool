package com.example.carpool.service.impl;

import com.example.carpool.model.binding.RegisterDTO;
import com.example.carpool.model.binding.UserDTO;
import com.example.carpool.model.entity.User;
import com.example.carpool.model.entity.UserRoles;
import com.example.carpool.repository.UserRepository;
import com.example.carpool.service.UserService;
import com.example.carpool.web.exceptions.UserAlreadyExistExeption;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import javax.management.relation.Role;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserDetailService userDetailService;

    public UserServiceImpl(UserRepository userRepository, UserDetailService userDetailService) {
        this.userRepository = userRepository;
        this.userDetailService = userDetailService;
    }

    @Override
    public User registerNewUserAccount(RegisterDTO registerDTO) {

        if (emailExists(registerDTO.getEmail())){
            throw new UserAlreadyExistExeption(
                    String.format("There is an account with that email address: %S", registerDTO.getEmail()));
        }
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        user.setPassword(registerDTO.getPassword());
        user.setRoles(EnumSet.of(UserRoles.USER));

        // todo da vidq dali da logvam usera tuk, ili sled login i potvarjdenie
        userDetailService.loadUserByUsername(registerDTO.getUsername());
        return userRepository.save(user);
    }

    @Override
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public User addRolesToUser(String username, Set<UserRoles> rolesToAdd) {
        User user = findByUsername(username);
        if (user != null) {
            Set<UserRoles> userRoles = user.getRoles(); // Retrieve the user's current roles
            userRoles.addAll(rolesToAdd); // Add new roles
            user.setRoles(userRoles); // Update user roles

            return userRepository.save(user); // Save changes to the database
        }
        return null; // Return null if the user does not exist
    }

//    @Override
//    public List<UserDTO> getAllUsers() {
//        List<User> users = userRepository.findAll();
//        return users.stream()
//                .map(this::convertToUserDTO) // Convert each User to UserDTO
//                .collect(Collectors.toList());
//    }
//
//    private UserDTO convertToUserDTO(User user) {
//        UserDTO userDTO = new UserDTO();
//        userDTO.se(user.getId());
//        userDTO.setName(user.getName());
//        userDTO.setEmail(user.getEmail());
//        userDTO.setPassword(user.getPassword());
//        userDTO.setRoles(user.getRoles());
//        // Set other properties as needed
//        return userDTO;
//    }
//@Override
//public String updateUser(UserUpdateDTO userUpdateDTO) {
//    String hashedPassword = passwordEncoder.encode(userUpdateDTO.getPassword());
//    User user = userRepository.findByEmail(userUpdateDTO.getEmail())
//            .orElseThrow(() -> new RuntimeException("User not found"));
//
//    user.setName(userUpdateDTO.getName());
//    user.setEmail(userUpdateDTO.getEmail());
//    user.setProvider(userUpdateDTO.getProvider());
//    user.setRoles(userUpdateDTO.getRoles());
//    user.setPassword(hashedPassword);
//    // Update other fields as necessary
//
//    userRepository.save(user);
//    return "User updated successfully!";
//}
//
//    @Override
//    public boolean deleteUser(int id) {
//        if (userRepository.existsById(id)) {
//            userRepository.deleteById(id);
//            return true; // User was deleted
//        }
//        return false; // User not found
//    }
//
//    @Override
//    public String deleteUsers( Map<String, Integer> request) {
//        int id = request.get("id");
//        if (userRepository.existsById(id)) {
//            userRepository.deleteById(id);
//            return "ok! "; // User was deleted
//        }
//        return "user not found!";
//    }
}
