package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScoreLog {
    private Long id;          // 主键，自增
    private Long userId;     // 用户ID
    private Integer type;    // 积分类型（比如：0-收入，1-支出）
    private Integer score;   // 积分值（正为加，负为减）
    private String remark;   // 备注说明
    private LocalDateTime createTime; // 记录时间
}