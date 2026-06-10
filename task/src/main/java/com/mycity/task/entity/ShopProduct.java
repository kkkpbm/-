package com.mycity.task.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShopProduct {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private BigDecimal price;
    private Integer status;
    private Long restaurantId;
    private LocalDateTime createTime;
}
