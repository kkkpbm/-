package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScoreGoods {
    private Long id;
    private String name;
    private String description;
    private Integer price;
    private String icon;
    private Integer stock;
    private Integer status;
    private LocalDateTime createTime;
}
