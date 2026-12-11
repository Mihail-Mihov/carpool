package com.example.carpool.service;
import java.util.List;

public interface CarApiService {

    List<String> getAllBrands();
    List<String> getModelsForBrand(String brand);
}
