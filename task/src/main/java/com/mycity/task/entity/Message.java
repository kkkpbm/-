package com.mycity.task.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Message {

    /**
     * 消息唯一标识，自增
     */
    private Long id;

    /**
     * 接收人ID，关联user表id
     */
    private Long userId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型：
     * 0-接单通知，1-审核通知，2-验收通知，3-评价通知，4-系统公告
     */
    private Integer type;

    /**
     * 是否已读：0-未读，1-已读
     */
    private Integer isRead;

    /**
     * 发送时间
     */
    private LocalDateTime createTime;
}