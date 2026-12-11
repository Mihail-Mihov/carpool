package com.example.carpool.service.impl;

import com.example.carpool.service.CarApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
public class CarApiServiceImpl implements CarApiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Cacheable("carBrands")
    public List<String> getAllBrands() {
        String url = "https://vpic.nhtsa.dot.gov/api/vehicles/GetMakesForVehicleType/car?format=json";
        Set<String> populetedBrands = Set.of("AUDI", "BMW", "MERCEDES-BENZ", "VOLKSWAGEN", "TOYOTA", "HONDA",
                "NISSAN", "MAZDA", "FORD", "PEUGEOT", "RENAULT", "CITROEN",
                "OPEL", "SKODA", "SEAT", "HYUNDAI", "KIA", "VOLVO", "FIAT",
                "ALFA ROMEO", "PORSCHE", "SUBARU", "MITSUBISHI", "SUZUKI", "CHEVROLET");

        try {
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode results = root.get("Results");

            List<String> brands = new ArrayList<>();
            if (results != null && results.isArray()) {
                for (JsonNode node : results) {
                    String makeName = node.get("Make_Name").asText().trim();
                    if (populetedBrands.contains(makeName.toUpperCase())) {
                        if (!brands.contains(makeName)) {
                                brands.add(makeName);
                        }
                    }
                }
            }
            Collections.sort(brands);
            return brands;
        } catch (Exception e) {
            e.printStackTrace();
            return List.of("BMW", "Audi", "Mercedes-Benz", "Volkswagen", "Toyota", "Ford", "Peugeot", "Renault");
        }
    }

    // Извличане на моделите за дадена марка
    @Cacheable(value = "carModels", key = "#brand")
    public List<String> getModelsForBrand(String brand) {
        if (brand == null || brand.isBlank()) {
            return Collections.emptyList();
        }

        String url = "https://vpic.nhtsa.dot.gov/api/vehicles/getmodelsformake/" + brand + "?format=json";
        try {
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode results = root.get("Results");

            List<String> models = new ArrayList<>();
            if (results != null && results.isArray()) {
                for (JsonNode node : results) {
                    String modelName = node.get("Model_Name").asText().trim();
                    if (!modelName.isEmpty()) {
                        models.add(modelName);
                    }
                }
            }
            Collections.sort(models);
            return models;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
