package com.mycity.task.service;

public interface ForumLikeService {
    boolean doLike(Long postId, Long userId);

    Long getLikeCount(Long postId);

    boolean isLike(Long postId, Long userId);

    java.util.Set<Long> getUserLikedPostIds(Long userId);
}
