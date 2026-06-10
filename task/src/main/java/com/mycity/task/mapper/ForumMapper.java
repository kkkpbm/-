package com.mycity.task.mapper;

import com.mycity.task.entity.ForumComment;
import com.mycity.task.entity.ForumPost;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ForumMapper {
    void save(ForumPost post);

    List<ForumPost> getPostList();

    void insertComment(@Param("comment") ForumComment comment);

    List<ForumComment> getCommentsByPostId(@Param("postId") Long postId);

    void incrementCommentCount(@Param("postId") Long postId);

    void deleteComment(@Param("commentId") Long commentId);

    ForumComment getCommentById(@Param("commentId") Long commentId);

    void decrementCommentCount(@Param("postId") Long postId);

    void incrementLikeCount(@Param("postId") Long postId);

    void decrementLikeCount(@Param("postId") Long postId);

    ForumPost getPostById(@Param("postId") Long postId);
}