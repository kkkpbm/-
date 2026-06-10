package com.mycity.task.service;

import com.mycity.task.entity.ForumComment;
import com.mycity.task.entity.ForumPost;

import java.util.List;

public interface ForumService {

    void save(ForumPost post);

    List<ForumPost> getPostList();

    void saveComment(ForumComment comment);

    List<ForumComment> getCommentsByPostId(Long postId);

    void deleteComment(Long commentId, Long userId);
}