package com.mycity.task.mapper;

import com.mycity.task.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


public interface InfoMapper {
    User getById(@Param("userId") Long userId);

    List<User> selectAllUser();

    List<Long> findAllAdminIds();

    void deleteById(@Param("userId") Long userId);

    Map<String, Object> getStatistics();
}
