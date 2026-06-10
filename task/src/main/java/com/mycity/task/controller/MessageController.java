package com.mycity.task.controller;

import com.mycity.task.entity.Message;
import com.mycity.task.entity.Result;
import com.mycity.task.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
public class MessageController {
    @Autowired
    private MessageService messageService;

    // 注入 Redis
    @Autowired
    private StringRedisTemplate redisTemplate;

    // 获取消息列表（查看后清空未读红点）
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }

        List<Message> list = messageService.getListByUserId(userId);
        redisTemplate.opsForValue().set("admin:unread:" + userId, "0");
        return Result.success(list);
    }

    // 标记已读
    @PostMapping("/read")
    public Result read(@RequestParam Long id) {
        messageService.markAsRead(id);
        return Result.success("已读");
    }

    // 获取未读消息数量（前端显示红点）
    @GetMapping("/unread")
    public Result getUnreadCount(@RequestParam(required = false) Long userId) { // 只改这里
        if (userId == null) {
            return Result.success(0);
        }

        String key = "admin:unread:" + userId;
        String count = redisTemplate.opsForValue().get(key);
        return Result.success(count == null ? 0 : Integer.parseInt(count));
    }
}