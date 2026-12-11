package com.example.carpool.repository;

import com.example.carpool.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {


    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    @Query("SELECT u.followers FROM User u where u.id = :id")
    Set<User> findByFollowers(@Param("id") Long id);
    @Query("SELECT u.following FROM User u where u.id = :id")
    Set<User> findByFollowing(@Param("id") Long id);
}

