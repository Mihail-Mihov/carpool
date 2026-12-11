package com.example.carpool.controllers;

import com.example.carpool.model.binding.LoginDTO;
import com.example.carpool.model.binding.UserDTO;
import com.example.carpool.service.AuthService;
import com.example.carpool.service.UserService;
import com.example.carpool.service.impl.ThymeleafService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private AuthenticationManager authenticationManager;
    private AuthService authService;
    private final UserService userService;
    private final ThymeleafService thymeleafService;

    public AuthController(UserService userService, ThymeleafService thymeleafService) {
        this.userService = userService;
        this.thymeleafService = thymeleafService;
    }

    @ModelAttribute("userDTO")
    public UserDTO userDTO(){
        return new UserDTO();
    }

    @GetMapping("/auth/login-request")
    public String showLoginForm(Model model) {

            model.addAttribute("user", new LoginDTO());
        return "fragments/login-form :: loginForm";
    }

    @PostMapping("/auth/save-name")
    public String saveName(@RequestParam String name, Model model) {
    //todo tova mai ne go polzvam
        model.addAttribute("user", "OBNOVEN USER");
        return "auth/display-name :: name";
    }


}
