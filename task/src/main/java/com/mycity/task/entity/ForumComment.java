package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ForumComment {

    private Long id;

    private Long postId;

    private Long userId;

    private String nickname;

    private String content;

    private Long parentId;

    private Integer likeCount;

    private LocalDateTime createTime;
}