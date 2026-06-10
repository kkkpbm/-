package com.mycity.task.controller;

import com.mycity.task.entity.ForumCategory;
import com.mycity.task.entity.ForumComment;
import com.mycity.task.entity.ForumPost;
import com.mycity.task.entity.Result;
import com.mycity.task.mapper.ForumCategoryMapper;
import com.mycity.task.service.ForumService;
import com.mycity.task.untils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/forum")
public class ForumController {

    @Autowired
    private ForumService forumService;

    @Autowired
    private ForumCategoryMapper forumCategoryMapper;

    // 获取分类列表
    @GetMapping("/category/list")
    public Result categoryList() {
        try {
            List<ForumCategory> list = forumCategoryMapper.listAll();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("获取分类失败");
        }
    }

    // 发布帖子
    @PostMapping("/publish")
    public Result publish(@RequestBody ForumPost post,
                          @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.get("userId").toString());
            String nickname = (String) claims.get("nickname");

            post.setUserId(userId);
            post.setNickname(nickname);

            forumService.save(post);
            return Result.success("发布成功");
        } catch (Exception e) {
            return Result.error("发布失败");
        }
    }

    // 获取帖子列表
    @GetMapping("/list")
    public Result list(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            JwtUtil.parseToken(token);

            List<ForumPost> list = forumService.getPostList();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("请先登录");
        }
    }

    // 获取帖子评论
    @GetMapping("/comments/{postId}")
    public Result getComments(@PathVariable Long postId,
                              @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            JwtUtil.parseToken(token);

            List<ForumComment> list = forumService.getCommentsByPostId(postId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("请先登录");
        }
    }

    // 发布评论
    @PostMapping("/comment")
    public Result comment(@RequestBody ForumComment comment,
                          @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.get("userId").toString());
            String nickname = (String) claims.get("nickname");

            comment.setUserId(userId);
            comment.setNickname(nickname);

            forumService.saveComment(comment);
            return Result.success("评论成功");
        } catch (Exception e) {
            return Result.error("评论失败");
        }
    }

    // 删除评论
    @DeleteMapping("/comment/{commentId}")
    public Result deleteComment(@PathVariable Long commentId,
                                @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.get("userId").toString());

            forumService.deleteComment(commentId, userId);
            return Result.success("删除成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("删除失败");
        }
    }
}