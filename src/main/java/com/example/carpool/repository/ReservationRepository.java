package com.example.carpool.repository;

import com.example.carpool.model.entity.Reservation;
import com.example.carpool.model.entity.Trip;
import com.example.carpool.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByUserAndTrip(User user, Trip trip);

    @Query("SELECT r.trip.id FROM Reservation r WHERE r.user = :user")
    List<Long> getReservedTripIdsForUser(@Param("user") User user);
}
