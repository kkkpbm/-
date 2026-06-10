package com.mycity.task.mapper;

import com.mycity.task.entity.Task;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TaskMapper {
    Task getTaskById(@Param("id") Integer id);
    void cancelTaskById(@Param("id") Integer id);
    List<Task> listAll();

    // 👇 分页查询（支持多条件筛选）
    List<Task> selectPage(
            @Param("offset") int offset,
            @Param("limit") int limit,
            @Param("serverModule") Integer serverModule,
            @Param("keyword") String keyword,
            @Param("status") Integer status
    );

    Long selectCount(
            @Param("serverModule") Integer serverModule,
            @Param("keyword") String keyword,
            @Param("status") Integer status
    );

    void insert(Task task);
    List<Task> getNewTaskList();

    List<Task> selectHomeList();

    List<Task> selectWaitAuditList();

    void updateAuditStatus(Integer taskId, Integer auditStatus);

    List<Task> getMyPublishTasks(Integer userId, Integer status);

    void updateById(Task task);

    int updateTaskStatusWhenReceive(Integer taskId);

    void deleteById(@Param("taskId") Integer taskId);
}