package com.mycity.task.service.impl;
import com.mycity.task.entity.Message;
import com.mycity.task.mapper.MessageMapper;
import com.mycity.task.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;
    @Override
    public List<Message> getListByUserId(Long userId) {
        return messageMapper.getListByUserId(userId);
    }

    @Override
    public void markAsRead(Long id) {
        messageMapper.markAsRead(id);
    }

    @Override
    public void save(Message message) {
        messageMapper.insert(message);
    }

}
