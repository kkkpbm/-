package com.mycity.task.service.impl;

import com.mycity.task.entity.Result;
import com.mycity.task.entity.Task;
import com.mycity.task.mapper.TaskMapper;
import com.mycity.task.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.management.Query;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskServiceImpl implements TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);

    @Autowired
    private TaskMapper taskMapper;

    @Override
    public void save(Task task) {
        logger.info("保存任务: title={}, userId={}, money={}", task.getTitle(), task.getUserId(), task.getMoney());
        taskMapper.insert(task);
    }

    @Override
    public Map<String, Object> page(int page, int size, Integer serverModule, String keyword, Integer status) {
        logger.info("分页查询任务: page={}, size={}, serverModule={}, keyword={}, status={}", page, size, serverModule, keyword, status);

        int offset = (page - 1) * size;
        List<Task> tasks = taskMapper.selectPage(offset, size, serverModule, keyword, status);
        Long total = taskMapper.selectCount(serverModule, keyword, status);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", tasks);

        logger.info("查询结果: total={}, records={}", total, tasks.size());
        return result;
    }
    @Override
    public Task getTaskById(Integer id) {
        logger.info("查询任务详情: id={}", id);
        Task task = taskMapper.getTaskById(id);
        if (task != null) {
            logger.info("任务详情: title={}, status={}", task.getTitle(), task.getStatus());
        } else {
            logger.warn("任务不存在: id={}", id);
        }
        return task;
    }

    @Override
    public void cancelTaskById(Integer id) {
        logger.info("取消任务: id={}", id);
        taskMapper.cancelTaskById(id);
    }

    @Override
    public Result getNewTaskList() {
        // 1. 查询数据库：按创建时间倒序（最新在前）
        List<Task> taskList = taskMapper.getNewTaskList();

        // 2. 返回成功结果（通用返回类 Result）
        return Result.success(taskList);
    }

    @Override
    public List<Task> homeList() {
        return taskMapper.selectHomeList();
    }

    @Override
    public List<Task> waitAuditList() {
        return taskMapper.selectWaitAuditList();
    }

    @Override
    public void auditTask(Integer taskId, Integer auditStatus) {
        taskMapper.updateAuditStatus(taskId, auditStatus);
    }

    @Override
    public List<Task> getMyPublishTasks(Integer userId, Integer status) {
        return taskMapper.getMyPublishTasks(userId, status);
    }

    @Override
    public void updateById(Task task) {
        taskMapper.updateById(task);
    }

    @Override
    public void deleteById(Integer taskId) {
        taskMapper.deleteById(taskId);
    }

}
