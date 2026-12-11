package com.example.carpool.service.impl;

import com.example.carpool.model.binding.RegisterDTO;
import com.example.carpool.model.binding.UserDTO;
import com.example.carpool.model.entity.*;
import com.example.carpool.repository.RoleRepository;
import com.example.carpool.repository.UserRepository;
import com.example.carpool.service.UserService;
import com.example.carpool.web.exceptions.EmailAlreadyExistsException;
import com.example.carpool.web.exceptions.UsernameAlreadyExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserDetailService userDetailService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    public UserServiceImpl(UserRepository userRepository, UserDetailService userDetailService,
                           BCryptPasswordEncoder passwordEncoder, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.userDetailService = userDetailService;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Override
    public User registerNewUserAccount(RegisterDTO registerDTO) {

        Role userRole = roleRepository.findByName(UserRoles.USER)
                .orElseThrow(() -> new RuntimeException("Ролята USER не е намерена"));

        if (emailExists(registerDTO.getEmail())){
            throw new EmailAlreadyExistsException();
        }
        if (usernameExists(registerDTO.getUsername())){
            throw new UsernameAlreadyExistsException();
        }
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        try(InputStream is = getClass().getResourceAsStream("/static/images/default-profile.png")) {
            if (is != null){
                byte[] bytes = is.readAllBytes();
                user.setProfileImage(bytes);
            } else {
                user.setProfileImage(null);
            }
        } catch (IOException e) {
            e.printStackTrace();
            user.setProfileImage(null);
        }

        user.setRoles(Set.of(userRole));

        return userRepository.save(user);
    }

    @Override
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    @Override
    public boolean usernameExists(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public User findById(Long id){
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public void saveUser(User user) {
        userRepository.save(user);
    }


    @Override
    public User addRolesToUser(String username, Set<Role> rolesToAdd) {
        User user = findByUsername(username);
        if (user != null) {
            Set<Role> userRoles = user.getRoles(); // Retrieve the user's current roles
            userRoles.addAll(rolesToAdd); // Add new roles
            user.setRoles(userRoles); // Update user roles

            return userRepository.save(user); // Save changes to the database
        }
        return null; // Return null if the user does not exist
    }

    @Override
    public String getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) return "Guest";

        String username = auth.getName();
        return userRepository.findByUsername(username)
                .map(User::getUsername)
                .orElse("Guest");

    }

    @Override
    public String updateName(String name) {
        Optional<User> user = userRepository.findByUsername(name);
        if (user.isPresent()) {
            user.get().setUsername(name);
            return user.get().getUsername();
        }
        return null;
    }

    @Override
    public void updateUserInfo(UserDTO userDTO) {
        User user = userRepository.findById(userDTO.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setFacebookLink(userDTO.getFacebookLink());
        user.setInstagramLink(userDTO.getInstagramLink());
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getCarBrand() != null && !userDTO.getCarBrand().isBlank()) {
            Car car = user.getCar();
            if (car == null) {
                car = new Car();
                car.setUser(user);
                user.setCar(car);
            }
            car.setCarBrand(userDTO.getCarBrand());
            car.setCarModel(userDTO.getCarModel());
            car.setCarYear(userDTO.getCarYear());
        }

        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setPhoneNumber(userDTO.getPhoneNumber());
        if (userDTO.getProfileImage() != null) {
            user.setProfileImage(userDTO.getProfileImage());
        }
        userRepository.save(user);
    }

    @Override
    @Transactional
    public UserDTO mapToUserDTO(User user) {
        if (user != null) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(user.getId());
            userDTO.setFirstName(user.getFirstName());
            userDTO.setLastName(user.getLastName());
            userDTO.setUsername(user.getUsername());

            if (user.getCar() != null) {
                userDTO.setCarBrand(user.getCar().getCarBrand());
                userDTO.setCarModel(user.getCar().getCarModel());
                userDTO.setCarYear(user.getCar().getCarYear());
            }
            userDTO.setInstagramLink(user.getInstagramLink());
            userDTO.setFacebookLink(user.getFacebookLink());
            userDTO.setEmail(user.getEmail());
            userDTO.setPhoneNumber(user.getPhoneNumber());
            userDTO.setProfileImage(user.getProfileImage());


            if (user.getFollowers() != null) {
                userDTO.setFollowers(new HashSet<>(user.getFollowers()));
            } else {
                userDTO.setFollowers(new HashSet<>());
            }

            if (user.getFollowing() != null) {
                userDTO.setFollowing(new HashSet<>(user.getFollowing()));
            } else {
                userDTO.setFollowing(new HashSet<>());
            }

            return userDTO;
        }
        return null;
    }

    @Transactional
    public void toggleFollow(Long loggedInUserId, Long targetUserId) {

        if (loggedInUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("Не можете да последвате себе си.");
        }

        User loggedInUser = userRepository.findById(loggedInUserId)
                .orElseThrow(() -> new IllegalArgumentException("Текущият потребител не е намерен"));

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Целевият потребител не е намерен"));

        if (loggedInUser.getFollowing().contains(targetUser)) {
            loggedInUser.getFollowing().remove(targetUser);
        } else {
            loggedInUser.getFollowing().add(targetUser);
        }

        userRepository.save(loggedInUser);
    }

    public boolean isFollowing(Long currentUserId, Long targetUserId) {
        User currentUser = userRepository.findById(currentUserId).orElse(null);
        User targetUser = userRepository.findById(targetUserId).orElse(null);
        if (currentUser == null || targetUser == null) return false;

        return currentUser.getFollowing().contains(targetUser);
    }

//
//        @Override
//    public List<UserDTO> getAllUsers() {
//        List<User> users = userRepository.findAll();
//        return users.stream()
//                .map(this::convertToUserDTO) // Convert each User to UserDTO
//                .collect(Collectors.toList());
//    }


//@Ove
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
