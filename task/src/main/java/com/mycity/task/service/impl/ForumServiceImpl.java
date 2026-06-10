package com.mycity.task.service.impl;

import com.mycity.task.entity.ForumComment;
import com.mycity.task.entity.ForumPost;
import com.mycity.task.mapper.ForumMapper;
import com.mycity.task.service.ForumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ForumServiceImpl implements ForumService {
    @Autowired
    private ForumMapper forumMapper;
    @Override
    public void save(ForumPost post) {
        forumMapper.save(post);
    }

    @Override
    public List<ForumPost> getPostList() {
        return forumMapper.getPostList();
    }

    @Override
    @Transactional
    public void saveComment(ForumComment comment) {
        forumMapper.insertComment(comment);
        forumMapper.incrementCommentCount(comment.getPostId());
    }

    @Override
    public List<ForumComment> getCommentsByPostId(Long postId) {
        return forumMapper.getCommentsByPostId(postId);
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        ForumComment comment = forumMapper.getCommentById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("只能删除自己的评论");
        }
        forumMapper.deleteComment(commentId);
        forumMapper.decrementCommentCount(comment.getPostId());
    }
}