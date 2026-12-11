package com.example.carpool.service;

import com.example.carpool.model.entity.Trip;
import com.example.carpool.model.entity.User;

import java.util.List;

public interface ReservationService {

    boolean hasUserReservedTrip(User user, Trip trip);
    void reserveTrip(User user, Trip trip);

    List<Long> getReservedTripIdsForUser(User user);
}
