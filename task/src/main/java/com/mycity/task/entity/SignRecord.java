package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class SignRecord {
    private Long id;
    private Long userId;
    private LocalDate signDate;
    private Integer continuousDays;
    private Integer rewardScore;
    private LocalDateTime createTime;
}