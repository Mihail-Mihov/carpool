package com.example.carpool.service.impl;

import com.example.carpool.model.entity.User;
import com.example.carpool.repository.UserRepository;
import com.example.carpool.service.FollowService;
import com.example.carpool.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class FollowServiceImpl implements FollowService {

    private final UserService userService;

    public FollowServiceImpl(UserService userService) {
        this.userService = userService;
    }


    @Override
    @Transactional
    public void follow(Long followerId, Long followedId) {
        if (followedId.equals(followerId)) return;
        User follower = userService.findById(followerId);
        User followed = userService.findById(followedId);
        if (follower != null && followed != null) {
            follower.getFollowing().add(followed);
            userService.saveUser(follower);
        }
    }

    @Override
    @Transactional
    public void unfollow(Long followerId, Long followedId) {
        if (followedId.equals(followerId)) return;
        User follower = userService.findById(followerId);
        User followed = userService.findById(followedId);
        if (follower != null && followed != null) {
            follower.getFollowing().remove(followed);
            userService.saveUser(follower);
        }
    }

    @Override
    public boolean isFollowing(Long followerId, Long followedId) {
        return false;
    }

    @Override
    public int countFollowers(Long userId) {
        return 0;
    }

    @Override
    public int countFollowing(Long userId) {
        return 0;
    }


}
