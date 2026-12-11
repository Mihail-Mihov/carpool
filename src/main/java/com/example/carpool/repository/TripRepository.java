package com.example.carpool.repository;

import com.example.carpool.model.entity.Trip;
import com.example.carpool.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripRepository  extends JpaRepository<Trip, Long> {

    @Query(value = """
            select * from trips
            order by departure_date desc, departure_time desc
            limit 10
            """, nativeQuery = true)
  List<Trip> findTop10TripsByDepartureDateDesc();



    @Query("SELECT t FROM Trip t WHERE t.driver.username = :username ORDER BY t.departureDate DESC, t.departureTime DESC")
    List<Trip> getCreatedTripsByUsername(@Param("username") String username);

    @Query("SELECT r.trip FROM Reservation r WHERE r.user.username = :username ORDER BY r.trip.departureDate DESC, r.trip.departureTime DESC")
    List<Trip> getJoinedTripsByUsername(@Param("username") String username);


  @Query("SELECT DISTINCT t.fromCity FROM Trip t WHERE LOWER(t.fromCity) LIKE LOWER(CONCAT('%', :query, '%')) " +
          "UNION " +
          "SELECT DISTINCT t.toCity FROM Trip t WHERE LOWER(t.toCity) LIKE LOWER(CONCAT('%', :query, '%'))")
  List<String> findDistinctCitiesByQuery(@Param("query") String query);


  @Query("SELECT t FROM Trip t WHERE " +
          ":query = '' OR " +
          "LOWER(t.fromCity) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
          "LOWER(t.toCity) LIKE LOWER(CONCAT('%', :query, '%'))")
  List<Trip> searchTripsByCities(@Param("query") String query);
}
