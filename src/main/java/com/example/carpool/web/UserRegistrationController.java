package com.example.carpool.web;

import com.example.carpool.model.binding.RegisterDTO;
import com.example.carpool.model.binding.UserDTO;
import com.example.carpool.model.entity.User;
import com.example.carpool.service.UserService;
import com.example.carpool.web.exceptions.UserAlreadyExistExeption;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/user")
public class UserRegistrationController {

    private final UserService userService;

    public UserRegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerUser(WebRequest request, Model model) {

        RegisterDTO user = new RegisterDTO();
        model.addAttribute("userDTO", user);
        return "register";
    }

    @PostMapping("/register")
    public ModelAndView registerUserAccount(
            @ModelAttribute("userDTO") @Valid RegisterDTO registerDTO,
            HttpServletRequest request, Errors errors) {

        ModelAndView mav = new ModelAndView();

        try {
                User registered = userService.registerNewUserAccount(registerDTO);
            } catch (UserAlreadyExistExeption еx) {
                mav.addObject("message", еx.getMessage());
                return mav;
            }
            return new ModelAndView("register", "userDTO", registerDTO);
    }


}
