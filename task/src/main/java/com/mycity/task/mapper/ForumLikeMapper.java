package com.mycity.task.mapper;

import com.mycity.task.entity.ForumLike;
import org.apache.ibatis.annotations.Param;

public interface ForumLikeMapper {

    void deleteByPostAndUser(Long postId, Long userId);

    ForumLike selectByPostAndUser(Long postId, Long userId);

    void insert(ForumLike like);

    Long countLikeByPostId(Long postId);

    java.util.List<Long> selectLikedPostIdsByUserId(@Param("userId") Long userId);

    java.util.List<Long> selectUserIdsByPostId(@Param("postId") Long postId);
}
