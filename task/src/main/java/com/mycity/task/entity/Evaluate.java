package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Evaluate {
    private Long id;
    private Long taskId;
    private Long fromUserId;
    private Long toUserId;
    private Integer score;
    private String content;
    private LocalDateTime createTime;
}