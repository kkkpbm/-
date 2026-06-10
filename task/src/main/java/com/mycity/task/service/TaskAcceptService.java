package com.mycity.task.service;

import com.mycity.task.entity.TaskAccept;

public interface TaskAcceptService {
    void save(TaskAccept accept);

    TaskAccept getByTaskIdAndUserId(Integer taskId, Integer loginUserId);
}
