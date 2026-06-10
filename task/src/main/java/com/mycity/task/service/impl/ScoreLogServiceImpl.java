package com.mycity.task.service.impl;

import com.mycity.task.entity.ScoreLog;
import com.mycity.task.mapper.ScoreLogMapper;
import com.mycity.task.service.ScoreLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ScoreLogServiceImpl implements ScoreLogService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScoreLogServiceImpl.class);
    
    @Autowired
    private ScoreLogMapper scoreLogMapper;
    
    @Override
    public List<ScoreLog> getScoreLog(Long userId) {
        logger.info("查询积分记录: userId={}", userId);
        List<ScoreLog> result = scoreLogMapper.getScoreLog(userId);
        logger.info("查询积分记录结果: userId={}, count={}", userId, result.size());
        return result;
    }

    @Override
    public void save(ScoreLog scoreLog) {
        logger.info("保存积分记录: userId={}, type={}, score={}, remark={}", 
                    scoreLog.getUserId(), scoreLog.getType(), scoreLog.getScore(), scoreLog.getRemark());
        scoreLogMapper.insert(scoreLog);
        logger.info("积分记录保存成功: id={}", scoreLog.getId());
    }
}
