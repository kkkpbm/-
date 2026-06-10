package com.mycity.task.service;

import com.mycity.task.entity.ScoreLog;
import java.util.List;

public interface ScoreLogService {
    List<ScoreLog> getScoreLog(Long userId);

    void save(ScoreLog scoreLog);
}
