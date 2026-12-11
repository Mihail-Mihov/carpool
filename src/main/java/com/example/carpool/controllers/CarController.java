package com.example.carpool.controllers;

import com.example.carpool.service.CarApiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/cars")
public class CarController {

    private final CarApiService carApiService;

    public CarController(CarApiService carApiService) {
        this.carApiService = carApiService;
    }

    @GetMapping("/models")
    public String getModelsForBrand(@RequestParam("carBrand") String carMake, Model model) {
        List<String> models = carApiService.getModelsForBrand(carMake);
        model.addAttribute("models", models);
        return "fragments/userFragments :: carModelSelect";
    }
}
