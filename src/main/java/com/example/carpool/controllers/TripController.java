package com.example.carpool.controllers;

import com.example.carpool.model.entity.Trip;
import com.example.carpool.model.entity.User;
import com.example.carpool.service.ReservationService;
import com.example.carpool.service.TripService;
import com.example.carpool.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;


@Controller
public class TripController {

    private final TripService tripService;
    private final UserService userService;
    private final ReservationService reservationService;

    public TripController(TripService tripService, UserService userService, ReservationService reservationService) {
        this.tripService = tripService;
        this.userService = userService;
        this.reservationService = reservationService;
    }

    @PostMapping("/trips/reserve/{id}")
    public String reserveTrip(@PathVariable Long id, Authentication authentication, Model model,
                              RedirectAttributes redirectAttributes) {

        if (authentication == null) {
            model.addAttribute("message", "Запази място след регистрация, или логин!");
            return "fragments/reservation-failed :: result";
        }

        Trip trip = tripService.findById(id);
        User user = userService.findByUsername(authentication.getName());


        if (reservationService.hasUserReservedTrip(user, trip)){
            model.addAttribute("message", "Вече си запазил място за това пътуване!");
            return "fragments/reservation-failed :: result";
        }

        if (trip.getDriver().getId().equals(user.getId())) {
            model.addAttribute("message", "Не можеш да запазиш място за твоето пътуване!");
            return "fragments/reservation-failed :: result";
        }

        if (trip == null || trip.getAvailableSeats() <= 0) {
            model.addAttribute("message", "Резервацията е неуспешна");
            return "fragments/reservation-failed :: result";
        }

        trip.setAvailableSeats(trip.getAvailableSeats() - 1);
        tripService.save(trip);
        reservationService.reserveTrip(user, trip);
        model.addAttribute("message", "Място запазено!");
        return "fragments/reservation-success :: result";
    }

    @GetMapping("/trips/new-trip-form")
    public String showAddForm(@RequestParam(required = false) String fromCity,
                              @RequestParam(required = false) String toCity,
                              Model model){
        Trip trip = new Trip();
        trip.setFromCity(fromCity);
        trip.setToCity(toCity);
        model.addAttribute("trip", trip);
        return "fragments/tripForm :: tripFormModal";
    }

    @PostMapping("/trips/newTrip")
    public String createTrip(@Valid @ModelAttribute Trip trip, BindingResult bindingResult,
                             RedirectAttributes redirectAttributes, Authentication authentication) {
        User byUsername = null;
        if (authentication != null) {
            byUsername = userService.findByUsername(authentication.getName());

            String firstName = byUsername.getFirstName();

            if (firstName != null && !byUsername.getFirstName().isBlank()) {
                trip.setDriverName(firstName);
            } else {
            trip.setDriverName(authentication.getName());
            }
            trip.setDriver(byUsername);
        }
        if (bindingResult.hasErrors() || authentication == null) {
            return "fragments/tripForm :: tripFormModal";
        }
        tripService.save(trip);
        redirectAttributes.addFlashAttribute("successMessage", "Пътуването е добавено успешно!");
        return "redirect:/home";
    }


    @GetMapping("/trips/{id}/modal-details")
    public String getTripModalDetails(@PathVariable Long id, Model model) {
        Trip trip = tripService.findById(id);
        if (trip == null) {
            return "fragments/tripFragments :: errorModal";
        }

        model.addAttribute("trip", trip);
        return "fragments/tripFragments :: tripModal";
    }

    @GetMapping("/trips/autocomplete")
    @ResponseBody
    public String autocompleteCities(@RequestParam(name = "q", required = false, defaultValue = "") String query) {
        if (query.trim().length() < 2) {
            return "";
        }

        List<String> matchingCities = tripService.findMatchingCities(query);
        StringBuilder htmlOptions = new StringBuilder();
        for (String city : matchingCities) {
            htmlOptions.append(String.format("<option value=\"%s\"></option>", city));
        }
        return htmlOptions.toString();
    }

    @GetMapping("/trips/search")
    public String searchTrips(@RequestParam(required = false, defaultValue = "") String query,
                              Model model,
                              Authentication authentication) {

        List<Trip> filteredTrips = tripService.searchTrips(query);
        model.addAttribute("lastTrips", filteredTrips);

        if (authentication != null && authentication.isAuthenticated()) {
            User loggedInUser = userService.findByUsername(authentication.getName());
            model.addAttribute("reservedTripIds", reservationService.getReservedTripIdsForUser(loggedInUser));
        }

        return "index :: tripsTableBody";
    }
}
