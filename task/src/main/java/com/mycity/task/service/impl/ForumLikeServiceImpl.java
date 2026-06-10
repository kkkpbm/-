package com.mycity.task.service.impl;

import com.mycity.task.entity.ForumLike;
import com.mycity.task.entity.ForumPost;
import com.mycity.task.entity.Message;
import com.mycity.task.mapper.ForumLikeMapper;
import com.mycity.task.mapper.ForumMapper;
import com.mycity.task.service.ForumLikeService;
import com.mycity.task.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ForumLikeServiceImpl implements ForumLikeService {

    private static final Logger logger = LoggerFactory.getLogger(ForumLikeServiceImpl.class);

    @Autowired
    private ForumLikeMapper forumLikeMapper;

    @Autowired
    private ForumMapper forumMapper;

    @Autowired
    private MessageService messageService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final String LIKE_KEY_PREFIX = "forum:like:";
    private static final String UNREAD_KEY_PREFIX = "admin:unread:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean doLike(Long postId, Long userId) {
        if (postId == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        String key = LIKE_KEY_PREFIX + postId;
        String userIdStr = userId.toString();

        // 1. 先查 Redis
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, userIdStr);

        if (Boolean.TRUE.equals(isMember)) {
            // 已点赞 → 取消点赞
            // 先更新 Redis（提高响应速度）
            stringRedisTemplate.opsForSet().remove(key, userIdStr);
            // 再更新数据库
            forumLikeMapper.deleteByPostAndUser(postId, userId);
            // 同步更新帖子的点赞数
            forumMapper.decrementLikeCount(postId);
            return false;
        }

        // 2. Redis 没有，查数据库
        ForumLike like = forumLikeMapper.selectByPostAndUser(postId, userId);

        if (like == null) {
            // 未点赞 → 点赞
            // 先更新 Redis（提高响应速度）
            stringRedisTemplate.opsForSet().add(key, userIdStr);
            // 再更新数据库
            like = new ForumLike();
            like.setPostId(postId);
            like.setUserId(userId);
            like.setCreateTime(LocalDateTime.now());
            forumLikeMapper.insert(like);
            // 同步更新帖子的点赞数
            forumMapper.incrementLikeCount(postId);

            // 发送消息通知给帖子作者
            sendLikeNotification(postId, userId);

            return true;
        }

        // 3. 取消点赞
        stringRedisTemplate.opsForSet().remove(key, userIdStr);
        forumLikeMapper.deleteByPostAndUser(postId, userId);
        forumMapper.decrementLikeCount(postId);
        return false;
    }

    /**
     * 发送点赞消息通知给帖子作者
     */
    private void sendLikeNotification(Long postId, Long userId) {
        try {
            // 查询帖子信息
            ForumPost post = forumMapper.getPostById(postId);
            if (post == null) {
                return;
            }

            // 不给自己发通知
            if (post.getUserId().equals(userId)) {
                return;
            }

            // 发送消息给帖子作者
            String content = userId + " 点赞了你的帖子《" + post.getTitle() + "》";
            Message message = new Message();
            message.setUserId(post.getUserId());
            message.setContent(content);
            message.setType(4); // 4-系统公告（点赞通知）
            message.setIsRead(0);
            message.setCreateTime(LocalDateTime.now());
            messageService.save(message);

            // 增加未读消息数
            stringRedisTemplate.opsForValue().increment(UNREAD_KEY_PREFIX + post.getUserId());

            logger.info("发送点赞通知成功: postId={}, fromUser={}, toUser={}", postId, userId, post.getUserId());
        } catch (Exception e) {
            logger.error("发送点赞通知失败: {}", e.getMessage());
        }
    }

    @Override
    public Long getLikeCount(Long postId) {
        if (postId == null) {
            return 0L;
        }
        // 先从Redis查总数
        String key = "forum:like:" + postId;
        Long count = stringRedisTemplate.opsForSet().size(key);
        // Redis没数据，查数据库并回写到Redis
        if (count == null || count == 0) {
            count = forumLikeMapper.countLikeByPostId(postId);
            // 如果数据库有数据，回写到Redis
            if (count > 0) {
                // 查询所有点赞用户ID，回写到Redis
                java.util.List<Long> userIds = forumLikeMapper.selectUserIdsByPostId(postId);
                if (userIds != null && !userIds.isEmpty()) {
                    for (Long uid : userIds) {
                        stringRedisTemplate.opsForSet().add(key, uid.toString());
                    }
                }
            }
        }
        return count;
    }

    @Override
    public boolean isLike(Long postId, Long userId) {
        String key = "forum:like:" + postId;
        return Boolean.TRUE.equals(stringRedisTemplate.opsForSet().isMember(key, userId.toString()));
    }

    @Override
    public java.util.Set<Long> getUserLikedPostIds(Long userId) {
        java.util.List<Long> list = forumLikeMapper.selectLikedPostIdsByUserId(userId);
        return list != null ? new java.util.HashSet<>(list) : java.util.Collections.emptySet();
    }
}