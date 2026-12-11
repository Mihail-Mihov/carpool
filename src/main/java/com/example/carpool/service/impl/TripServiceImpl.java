package com.example.carpool.service.impl;

import com.example.carpool.model.entity.Trip;
import com.example.carpool.repository.TripRepository;
import com.example.carpool.service.TripService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;

    public TripServiceImpl(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    public List<Trip> getLastAddedTrips(){
        return tripRepository.findTop10TripsByDepartureDateDesc();
    }

    @Override
    public Trip findById(Long id) {
        return tripRepository.findById(id).orElse(null);
    }

    @Override
    public void save(Trip trip) {
        tripRepository.save(trip);
    }

    @Override
    public List<Trip> getCreatedTripsByUsername(String currentUsername) {
        return tripRepository.getCreatedTripsByUsername(currentUsername);
    }

    @Override
    public List<Trip> getJoinedTripsByUsername(String currentUsername) {
        return tripRepository.getJoinedTripsByUsername(currentUsername);
    }

    @Override
    public List<String> findMatchingCities(String query) {
        return tripRepository.findDistinctCitiesByQuery(query.toLowerCase());
    }

    @Override
    public List<Trip> searchTrips(String query) {
        String cleanQuery = query != null ? query.trim() : "";
        return tripRepository.searchTripsByCities(cleanQuery);
    }

}
