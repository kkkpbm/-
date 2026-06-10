package com.mycity.task.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TakeawayRestaurant {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private BigDecimal rating;
    private Integer status;
    private LocalDateTime createTime;
}
