package com.mycity.task.entity;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ForumLike {
    private Long id;            // 主键自增
    private Long postId;        // 帖子ID
    private Long userId;        // 点赞用户ID
    private LocalDateTime createTime; // 点赞时间
}