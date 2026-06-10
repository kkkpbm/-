package com.mycity.task.service.impl;

import com.mycity.task.entity.TaskAccept;
import com.mycity.task.mapper.TaskAcceptMapper;
import com.mycity.task.service.TaskAcceptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TaskAcceptServiceImpl implements TaskAcceptService {
    @Autowired
    private TaskAcceptMapper taskAcceptMapper;
    @Override
    public void save(TaskAccept accept) {
            taskAcceptMapper.insert(accept);
    }

    @Override
    public TaskAccept getByTaskIdAndUserId(Integer taskId, Integer loginUserId) {
        return taskAcceptMapper.getByTaskIdAndUserId(taskId,loginUserId);
    }
}
