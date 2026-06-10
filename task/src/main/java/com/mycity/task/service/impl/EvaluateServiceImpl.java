package com.mycity.task.service.impl;

import com.mycity.task.entity.Evaluate;
import com.mycity.task.mapper.EvaluateMapper;
import com.mycity.task.service.EvaluateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvaluateServiceImpl implements EvaluateService {
    @Autowired
    private EvaluateMapper evaluateMapper;
    @Override
    public void addEvaluate(Long taskId, Long fromUserId, Long toUserId, Integer score, String content) {
        evaluateMapper.addEvaluate(taskId,fromUserId,toUserId,score,content);
    }

    @Override
    public List<Evaluate> listByTaskId(Long taskId) {
        return evaluateMapper.listByTaskId(taskId);
    }

}
