package com.mycity.task.mapper;

import com.mycity.task.entity.Evaluate;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EvaluateMapper {

    void addEvaluate(
            @Param("taskId") Long taskId,
            @Param("fromUserId") Long fromUserId,
            @Param("toUserId") Long toUserId,
            @Param("score") Integer score,
            @Param("content") String content
    );


    List<Evaluate> listByTaskId(@Param("taskId") Long taskId);
}