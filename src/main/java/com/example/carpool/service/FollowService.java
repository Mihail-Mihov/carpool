package com.example.carpool.service;

public interface FollowService {

    void follow(Long followerId, Long followedId);
    void unfollow(Long followerId, Long followedId);
    boolean isFollowing(Long followerId, Long followedId);
    int countFollowers(Long userId);
    int countFollowing(Long userId);
}
