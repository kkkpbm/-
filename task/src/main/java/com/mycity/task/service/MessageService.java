package com.mycity.task.service;

import com.mycity.task.entity.Message;

import java.util.List;

public interface MessageService {
    List<Message> getListByUserId(Long userId);

    void markAsRead(Long id);
    void save(Message message);
}
