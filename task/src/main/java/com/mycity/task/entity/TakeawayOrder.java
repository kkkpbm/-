package com.mycity.task.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TakeawayOrder {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long restaurantId;
    private String restaurantName;
    private String productIds;
    private String productNames;
    private BigDecimal totalPrice;
    private Integer status;
    private String address;
    private String phone;
    private String remark;
    private String adminRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}