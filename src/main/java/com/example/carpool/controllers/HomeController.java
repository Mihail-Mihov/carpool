package com.example.carpool.controllers;

import com.example.carpool.model.binding.AuthResponseDTO;
import com.example.carpool.model.binding.LoginDTO;
import com.example.carpool.model.binding.RegisterDTO;
import com.example.carpool.model.entity.Trip;
import com.example.carpool.model.entity.User;
import com.example.carpool.service.AuthService;
import com.example.carpool.service.ReservationService;
import com.example.carpool.service.TripService;
import com.example.carpool.service.UserService;
import com.example.carpool.service.impl.ThymeleafService;
import com.example.carpool.service.impl.UserServiceImpl;
import com.example.carpool.web.exceptions.EmailAlreadyExistsException;
import com.example.carpool.web.exceptions.UsernameAlreadyExistsException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.util.List;

@Controller
public class HomeController {

    private final UserService userService;
    private final AuthService authService;
    private final ThymeleafService thymeleafService;
    private final TripService tripService;
    private final ReservationService reservationService;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    public HomeController(UserService userService, AuthService authService, ThymeleafService thymeleafService, TripService tripService, ReservationService reservationService) {
        this.userService = userService;
        this.authService = authService;
        this.thymeleafService = thymeleafService;
        this.tripService = tripService;
        this.reservationService = reservationService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model, Authentication authentication) {

        List<Trip> lastAddedTrips = tripService.getLastAddedTrips();
        model.addAttribute("lastTrips", lastAddedTrips);

        if (authentication != null && authentication.isAuthenticated()) {
            User loggedInUser = userService.findByUsername(authentication.getName());
            if (loggedInUser != null) {
                List<Long> reservedTripIds = reservationService.getReservedTripIdsForUser(loggedInUser);
                model.addAttribute("reservedTripIds", reservedTripIds);
            }
        }

        return "index";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("registerDTO") @Valid RegisterDTO registerDTO,
                               BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerNewUserAccount(registerDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Успешна регистрация!");
            return "redirect:/home";
        } catch (UsernameAlreadyExistsException e) {
            bindingResult.rejectValue("username", "error.username", e.getMessage());
            return "register";

        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "error.email", e.getMessage());
            return "register";
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@ModelAttribute @Valid LoginDTO loginDTO, Model model,
                                       BindingResult bindingResult ,HttpServletResponse response) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", loginDTO);
            String fragment = thymeleafService.renderFragment(
                        "fragments/login-form", model.asMap());
            return ResponseEntity.ok(fragment);
        }

        try {
            //01 - Receive the token from AuthService
            AuthResponseDTO authResponseDto = authService.login(loginDTO);

            logger.info("User authenticated successfully: {}", loginDTO.getUsername());
            // 🍪 Създаване на JWT cookie
            ResponseCookie jwtCookie = ResponseCookie.from("jwt", authResponseDto.getAccessToken())
                    .httpOnly(true)
                    .secure(true)
                    .path("/")
                    .maxAge(Duration.ofHours(1))
                        .sameSite("Lax")
                    .build();
            return ResponseEntity.ok()
                    .header("Set-Cookie", jwtCookie.toString())
                    .header("HX-Trigger", "loginSuccess")
                    .build();

        } catch (AuthenticationException e) {
            logger.error("Authentication failed for user: {}", loginDTO.getUsername());
            model.addAttribute("user", loginDTO);
            model.addAttribute("error", "Невалидно потребителско име или парола");

            String renderedFragment = thymeleafService.renderFragment("fragments/login-form", model.asMap());
            return ResponseEntity.ok(renderedFragment);


        }
    }
}