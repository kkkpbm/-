package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScoreOrder {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long goodsId;
    private String goodsName;
    private Integer scoreCost;
    private Integer status;
    private String remark;
    private String adminRemark;
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
    
    private String userName;
}