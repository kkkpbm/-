package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ForumCategory {

    private Long id;

    private String name;

    private Integer sort;

    private Integer status;

    private LocalDateTime createTime;
}