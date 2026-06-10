package com.mycity.task.service;

import com.mycity.task.entity.Evaluate;

import java.util.List;

public interface EvaluateService {
    void addEvaluate(Long taskId, Long fromUserId, Long toUserId, Integer score, String content);

    List<Evaluate> listByTaskId(Long taskId);
}
