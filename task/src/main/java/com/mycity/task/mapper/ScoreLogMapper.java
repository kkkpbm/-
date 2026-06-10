package com.mycity.task.mapper;

import com.mycity.task.entity.ScoreLog;
import java.util.List;

public interface ScoreLogMapper {
    List<ScoreLog> getScoreLog(Long userId);

    void insert(ScoreLog scoreLog);
}
