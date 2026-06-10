package com.mycity.task.controller;
import com.mycity.task.entity.Result;
import com.mycity.task.service.ForumLikeService;
import com.mycity.task.untils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/forum")
public class ForumLikeController {

    @Autowired
    private ForumLikeService forumLikeService;
    @PostMapping("/like/{postId}")
    public Result like(@PathVariable Long postId,
                       @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.get("userId").toString());

            // 执行点赞/取消点赞
            boolean isLiked = forumLikeService.doLike(postId, userId);

            if (isLiked) {
                return Result.success("点赞成功");
            } else {
                return Result.success("取消点赞成功");
            }

        } catch (Exception e) {
            return Result.error("操作失败");
        }
    }

    // 查询帖子总点赞数
    @GetMapping("/count/{postId}")
    public Result getLikeCount(@PathVariable Long postId,
                               @RequestHeader("Authorization") String tokenHeader) {
        try {
            JwtUtil.parseToken(tokenHeader.replace("Bearer ", ""));
        } catch (Exception ignored) {}
        return Result.success(forumLikeService.getLikeCount(postId));
    }

    // 批量查询当前用户点赞过的帖子ID
    @GetMapping("/my-likes")
    public Result getMyLikes(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.get("userId").toString());

            java.util.Set<Long> ids = forumLikeService.getUserLikedPostIds(userId);
            return Result.success(ids != null ? ids : java.util.Collections.emptySet());
        } catch (Exception e) {
            return Result.error("请先登录");
        }
    }
}
