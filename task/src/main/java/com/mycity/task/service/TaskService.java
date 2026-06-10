package com.mycity.task.service;

import com.mycity.task.entity.Result;
import com.mycity.task.entity.Task;

import javax.management.Query;
import java.util.List;
import java.util.Map;

public interface TaskService {
    void save(Task task);

    Map<String, Object> page(int page, int size, Integer serverModule, String keyword, Integer status);

    Task getTaskById(Integer id);

    void cancelTaskById(Integer id);

    Result getNewTaskList();

    List<Task> homeList();

    List<Task> waitAuditList();

    void auditTask(Integer taskId, Integer auditStatus);

    List<Task> getMyPublishTasks(Integer userId, Integer status);

    void updateById(Task task);

    void deleteById(Integer taskId);
}
