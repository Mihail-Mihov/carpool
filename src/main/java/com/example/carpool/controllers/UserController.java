package com.example.carpool.controllers;

import com.example.carpool.model.binding.UserDTO;
import com.example.carpool.model.entity.User;
import com.example.carpool.service.CarApiService;
import com.example.carpool.service.ReservationService;
import com.example.carpool.service.TripService;
import com.example.carpool.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
public class UserController {

    private final UserService userService;
    private final TripService tripService;
    private final CarApiService carApiService;
    private final ReservationService reservationService;

    public UserController(UserService userService, TripService tripService, CarApiService carApiService, ReservationService reservationService) {
        this.userService = userService;
        this.tripService = tripService;
        this.carApiService = carApiService;
        this.reservationService = reservationService;
    }

    @ModelAttribute("userDTO")
    private UserDTO getCurrentLoggedUser(Authentication authentication){
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            return null;
        }
        User user = userService.findByUsername(authentication.getName());
        return userService.mapToUserDTO(user);
        }

    @GetMapping("/api/user")
    public String userProfile(Model model, Authentication authentication){

        String currentUsername = authentication.getName();
        User currentUser = userService.findByUsername(currentUsername);

        model.addAttribute("profileUser", currentUser); // 👈 Добавено за панела с приятели
        model.addAttribute("loggedUserId", currentUser.getId());
        model.addAttribute("isCurrentUser", true);
        model.addAttribute("createdTrips", tripService.getCreatedTripsByUsername(currentUsername));
        model.addAttribute("joinedTrips", tripService.getJoinedTripsByUsername(currentUsername));
        model.addAttribute("allBrands", carApiService.getAllBrands());

        List<Long> reservedTripIds = reservationService.getReservedTripIdsForUser(currentUser);
        model.addAttribute("reservedTripIds", reservedTripIds);

        return "userProfile";
    }

    @GetMapping("/api/userInfo")
    public String userInfo(Model model){
        model.addAttribute("isCurrentUser", true);
        return "fragments/userFragments :: userInfo";
    }

    @GetMapping("/api/updateUserInfo")
    public String updateUserInfo(Model model){
        model.addAttribute("allBrands", carApiService.getAllBrands());
        model.addAttribute("isCurrentUser", true);
        return "fragments/userFragments :: update";
    }

    @PostMapping("/api/updateUserInfoWithChanges")
    public String updateUserInfoWithChanges(@ModelAttribute UserDTO user, Model model, BindingResult result){
        model.addAttribute("isCurrentUser", true);
        if (result.hasErrors()) {
            model.addAttribute("userDTO", user);
            return "fragments/userFragments :: update"; // Връщаш формата с грешки
        }

        userService.updateUserInfo(user);
        return "fragments/userFragments :: userInfo";
    }

    @GetMapping("/api/userSocials")
    public String userSocials(Model model){
        model.addAttribute("isCurrentUser", true);
        return "fragments/userFragments :: userSocials";
    }

    @GetMapping("/api/updateUserSocials")
    public String updateUserSocials(Model model){
        model.addAttribute("isCurrentUser", true);
        return "fragments/userFragments :: updateUserSocials";
    }

    @PostMapping("/api/updateUserSocials")
    public String updateUserSocialsWithChanges(@ModelAttribute UserDTO user,BindingResult result, Model model){

        model.addAttribute("isCurrentUser", true);

        if (result.hasErrors()) {
            return "fragments/userFragments :: updateUserSocials";
        }
        userService.updateUserInfo(user);
        return "fragments/userFragments :: userSocials";
    }

    @PostMapping("/api/user/uploadProfilePicture")
    public String uploadProfilePicture(@RequestParam("image")MultipartFile file, Model model) throws IOException {

        if (!file.isEmpty()) {
            User currentUser = userService.findByUsername(userService.getCurrentUser());
            currentUser.setProfileImage(file.getBytes());
            userService.saveUser(currentUser);
        }

        return "redirect:/api/user";
    }

    @GetMapping("/api/image/{id}")
    @ResponseBody
    public byte[] getImage(@PathVariable Long id){
        User updatedUser = userService.findById(id);
        if (updatedUser != null) {
            return updatedUser.getProfileImage();
        }
        return null;
    }

    @GetMapping("/users/{id}")
    public String viewUserProfile(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes,
                                  Authentication authentication){

        User targetUser = userService.findById(id);
        if(targetUser == null) {
            redirectAttributes.addFlashAttribute("successMessage", "Няма намерен потребител!");
            return "redirect:/home";
        }

        UserDTO profileUserDTO = userService.mapToUserDTO(targetUser);


        User loggedInUser = null;
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
            loggedInUser = userService.findByUsername(authentication.getName());
        }

        boolean isCurrent = loggedInUser != null && loggedInUser.getId().equals(targetUser.getId());

        if (loggedInUser != null) {
            List<Long> reservedTripIds = reservationService.getReservedTripIdsForUser(loggedInUser);
            model.addAttribute("reservedTripIds", reservedTripIds);
            model.addAttribute("loggedUserId", loggedInUser.getId());
            model.addAttribute("isFollowing", userService.isFollowing(loggedInUser.getId(), targetUser.getId()));
        } else {
            model.addAttribute("loggedUserId", null);
            model.addAttribute("isFollowing", false);
        }

        model.addAttribute("profileUser", profileUserDTO);
        model.addAttribute("otherUser", targetUser);
        model.addAttribute("userDTO", userService.mapToUserDTO(targetUser)); // За да не гърми ако превключва изгледи
        model.addAttribute("isCurrentUser", isCurrent);

        model.addAttribute("createdTrips", tripService.getCreatedTripsByUsername(targetUser.getUsername()));
        model.addAttribute("joinedTrips", tripService.getJoinedTripsByUsername(targetUser.getUsername()));

        return "userProfile";
    }


    @PostMapping("/users/{id}/follow")
    public String followUnfollowUser(@PathVariable Long id, Model model, Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        User loggedInUser = userService.findByUsername(authentication.getName());

        userService.toggleFollow(loggedInUser.getId(), id);

        boolean isFollowing = userService.isFollowing(loggedInUser.getId(), id);

        model.addAttribute("targetUser", userService.mapToUserDTO(userService.findById(id)));
        model.addAttribute("isFollowing", isFollowing);

        return "fragments/userFragments :: followButton(targetUser=${targetUser})";
    }

}
