package com.mycity.task.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskAccept {
    private Long id;          // bigint 对应 Long
    private Long taskId;      // 驼峰命名
    private Long userId;
    private Integer status;
    private LocalDateTime createTime;
}
