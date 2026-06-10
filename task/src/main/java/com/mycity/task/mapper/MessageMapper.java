package com.mycity.task.mapper;

import com.mycity.task.entity.Message;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MessageMapper {
    List<Message> getListByUserId(@Param("userId") Long userId);

    void markAsRead(@Param("id") Long id);

    void insert(Message message);
}
