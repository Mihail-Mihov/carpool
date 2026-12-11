package com.example.carpool.service;
import com.example.carpool.model.entity.Trip;

import java.util.List;


public interface TripService {

    List<Trip> getLastAddedTrips();
    Trip findById(Long id);
    void save(Trip trip);

    List<Trip> getCreatedTripsByUsername(String currentUsername);
    List<String> findMatchingCities(String query);
    List<Trip> searchTrips(String query);
    List<Trip>  getJoinedTripsByUsername(String currentUsername);
}
