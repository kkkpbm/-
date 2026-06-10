package com.mycity.task.mapper;

import com.mycity.task.entity.TaskAccept;

public interface TaskAcceptMapper {
    void insert(TaskAccept accept);

    TaskAccept getByTaskIdAndUserId(Integer taskId, Integer loginUserId);
}
