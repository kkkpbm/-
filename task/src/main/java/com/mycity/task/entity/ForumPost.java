package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ForumPost {

    private Long id;

    private Long userId;

    private String nickname;

    private String title;

    private String content;

    private Long categoryId;

    private String imgList;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    private Integer collectCount;

    private Integer status;

    private Integer isTop;

    private Integer isEssence;

    private Integer isAnonymous;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime lastCommentTime;
}