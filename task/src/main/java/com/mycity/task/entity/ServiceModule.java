package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ServiceModule {
    private Integer id;
    private String title;
    private String description;
    private String icon;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}