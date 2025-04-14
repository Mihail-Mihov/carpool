package com.example.carpool.controllers;

import com.example.carpool.model.binding.AuthResponseDTO;
import com.example.carpool.model.binding.LoginDTO;
import com.example.carpool.model.binding.RefreshTokenRequest;
import com.example.carpool.model.binding.RegisterDTO;
import com.example.carpool.model.entity.User;
import com.example.carpool.service.AuthService;
import com.example.carpool.service.JwtService;
import com.example.carpool.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/auth")
public class AuthController {


    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private AuthService authService;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserService userService;
    @GetMapping("/register")
    public String showRegistrationForm() {
        logger.info("Accessing registration form");
        return "register";
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterDTO registerDTO) {
        try {
            logger.info("Registering user with registerDTO: {}", registerDTO);
            userService.registerNewUserAccount(registerDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
        } catch (Exception e) {
            logger.error("Error registering user: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error registering user: " + e.getMessage());
        }
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO) {
        try {
            //01 - Receive the token from AuthService
            AuthResponseDTO authResponseDto = authService.login(loginDTO);


            // Log after successful authentication
            //  logger.info("User authenticated successfully: {}", loginDTO.getEmail());


            //03 - Return the response to the user
            return new ResponseEntity<>(authResponseDto, HttpStatus.OK);
        } catch (AuthenticationException e) {
            logger.error("Authentication failed for user: {}", loginDTO.getUsername());

            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

        }
    }
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@RequestBody RefreshTokenRequest refreshTokenRequest){
        AuthResponseDTO authResponseDto =  authService.refreshToken(refreshTokenRequest);
        return new  ResponseEntity<>(authResponseDto, HttpStatus.OK);
    }

    @GetMapping("/protected-endpoint")
    @ResponseBody // Indicates that the response is directly the body
    public ResponseEntity<?> getUserInfo(Authentication authentication) {
        // Retrieve the logged-in user
        String username = authentication.getName(); // The username
        // Retrieve user information from the UserService
        User user = userService.findByUsername(username); // Make sure you have a method to retrieve the user
        if (user != null) {
            return ResponseEntity.ok(user); // Return user information
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
    }


    @GetMapping("/index")
    public String home(Model model, Authentication authentication) {
        logger.info("Accessing home page");

        // Retrieve the logged-in user
        String username = authentication.getName(); // The username

        // Retrieve user information from the UserService
        User user = userService.findByUsername(username); // Make sure you have a method to retrieve the user

        // Add the user to the model so that it is accessible in the template
        model.addAttribute("user", user);

        return "index"; // Returns the name of the Thymeleaf view
    }
}
