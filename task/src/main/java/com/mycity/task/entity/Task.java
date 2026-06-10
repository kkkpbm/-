package com.mycity.task.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Task {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private Double money;
    //任务流程状态
    private Integer status;
    //任务审核状态
    private Integer auditStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
    private LocalDateTime createTime;

    private String nickname;
    private Integer serverModule;

    public void setTakerId(Integer userId) {
    }
}
