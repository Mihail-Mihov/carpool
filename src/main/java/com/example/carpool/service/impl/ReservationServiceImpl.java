package com.example.carpool.service.impl;

import com.example.carpool.model.entity.Reservation;
import com.example.carpool.model.entity.Trip;
import com.example.carpool.model.entity.User;
import com.example.carpool.repository.ReservationRepository;
import com.example.carpool.service.ReservationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository repository;

    public ReservationServiceImpl(ReservationRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean hasUserReservedTrip(User user, Trip trip) {
        return repository.existsByUserAndTrip(user, trip);
    }

    @Override
    public void reserveTrip(User user, Trip trip) {
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setTrip(trip);
        repository.save(reservation);
    }

    @Override
    public List<Long> getReservedTripIdsForUser(User user) {
        return repository.getReservedTripIdsForUser(user);
    }

}
