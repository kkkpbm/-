package com.mycity.task.controller;

import com.mycity.task.entity.*;
import com.mycity.task.mapper.TaskMapper;
import com.mycity.task.service.*;
import com.mycity.task.untils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/task")
public class TaskController {

    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private TaskAcceptService taskAcceptService;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private ScoreLogService scoreLogService;
    @PostMapping("/add")
    public Result addTask(@RequestBody Task task, @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("userId");

            if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
                return Result.error("任务标题不能为空");
            }
            if (task.getContent() == null || task.getContent().trim().isEmpty()) {
                return Result.error("任务内容不能为空");
            }
            if (task.getMoney() == null || task.getMoney() <= 0) {
                return Result.error("赏金必须大于0");
            }
            if (task.getEndTime() == null || task.getEndTime().isBefore(LocalDateTime.now())) {
                return Result.error("截止时间必须晚于当前时间");
            }

            task.setUserId(userId);
            task.setStatus(TaskStatus.PENDING.getCode());
            task.setCreateTime(LocalDateTime.now());
            task.setAuditStatus(0); // 待审核
            taskService.save(task);
            logger.info("用户 userId={} 发布任务成功: title={}", userId, task.getTitle());

            // 发布任务奖励积分+5
            int addScore = 5;
            userService.addScore(userId.longValue(), addScore);

            // 写入积分流水
            ScoreLog scoreLog = new ScoreLog();
            scoreLog.setUserId(userId.longValue());
            scoreLog.setType(0);
            scoreLog.setScore(addScore);
            scoreLog.setRemark("发布任务奖励积分");
            scoreLog.setCreateTime(LocalDateTime.now());
            scoreLogService.save(scoreLog);

            // ======================== 【关键：发通知给管理员】 ========================
            String content = "用户发布了新任务：" + task.getTitle();

            // 1. 查询所有管理员 ID
            List<Long> adminIds = userService.findAllAdminIds();

            for (Long adminId : adminIds) {

                Message message = new Message();
                message.setUserId((long) adminId.intValue());
                message.setContent(content);
                message.setIsRead(0);
                message.setType(1);
                messageService.save(message);

                // 3. Redis 未读计数 +1
                redisTemplate.opsForValue().increment("admin:unread:" + adminId);
            }
            // ========================================================================

            return Result.success(task);
        } catch (Exception e) {
            logger.error("发布任务失败: {}", e.getMessage());
            return Result.error("token无效或已过期");
        }
    }

    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer serverModule) {
        try {
            Map<String, Object> result = taskService.page(page, size, serverModule, keyword, status);

            logger.info("查询任务列表: page={}, size={}, serverModule={}, keyword={}, status={}, total={}",
                    page, size, serverModule, keyword, status, result.get("total"));

            return Result.success(result);
        } catch (Exception e) {
            logger.error("查询任务列表失败: {}", e.getMessage());
            return Result.error("查询失败");
        }
    }

    @GetMapping("/detail")
    public Result detail(@RequestParam("id") Integer id) {
        try {
            Task task = taskService.getTaskById(id);
            if (task == null) {
                logger.warn("查询任务详情失败: 任务不存在, id={}", id);
                return Result.error("任务不存在");
            }
            return Result.success(task);
        } catch (Exception e) {
            logger.error("查询任务详情失败: id={}, error={}", id, e.getMessage());
            return Result.error("查询失败");
        }
    }

    @PostMapping("/cancel")
    public Result cancel(@RequestParam("id") Integer id, @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("userId");

            Task task = taskService.getTaskById(id);
            if (task == null) {
                logger.warn("取消任务失败: 任务不存在, id={}", id);
                return Result.error("任务不存在");
            }

            if (!userId.equals(task.getUserId())) {
                logger.warn("取消任务失败: 无权限, taskUserId={}, currentUserId={}", task.getUserId(), userId);
                return Result.error("无权取消此任务");
            }

            if (task.getStatus().equals(TaskStatus.CANCELLED.getCode())) {
                logger.warn("取消任务失败: 任务已取消, id={}", id);
                return Result.error("任务已取消");
            }
            if (task.getStatus().equals(TaskStatus.COMPLETED.getCode())) {
                logger.warn("取消任务失败: 任务已完成, id={}", id);
                return Result.error("任务已完成，无法取消");
            }

            taskService.cancelTaskById(id);
            logger.info("取消任务成功: id={}, userId={}", id, userId);

            return Result.success("任务取消成功");
        } catch (Exception e) {
            logger.error("取消任务失败: id={}, error={}", id, e.getMessage());
            return Result.error("取消失败");
        }
    }

     @GetMapping("/newList")
     public Result newList() {
         return taskService.getNewTaskList();

}
    // 首页任务列表（只显示审核通过）
    @GetMapping("/homeList")
    public Result homeList() {
        List<Task> list = taskService.homeList();
        return Result.success(list);
    }

    // 审核员：待审核列表
    @GetMapping("/waitAudit")
    public Result waitAudit(@RequestHeader("Authorization") String tokenHeader) {
        if (!isAdmin(tokenHeader)) return Result.error("权限不足，仅管理员可操作");
        List<Task> list = taskService.waitAuditList();
        return Result.success(list);
    }

    // 审核员：审核通过/驳回
    @PostMapping("/audit")
    public Result audit(@RequestParam Integer taskId,
                        @RequestParam Integer auditStatus,
                        @RequestHeader("Authorization") String tokenHeader) {
        if (!isAdmin(tokenHeader)) return Result.error("权限不足，仅管理员可操作");
        taskService.auditTask(taskId, auditStatus);
        return Result.success("审核成功");
    }

    private boolean isAdmin(String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            return role != null && role == 1;
        } catch (Exception e) {
            return false;
        }
    }




    // 我的发布
    @GetMapping("/my-publish")
    public Result mypublish(@RequestHeader("Authorization") String tokenHeader,
                            @RequestParam(value = "status", required = false) Integer status) {
        try {
            // 1. 从token解析当前登录用户ID
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("userId");

            // 2. 调用service查询【当前用户发布的所有任务】（支持按状态筛选）
            List<Task> taskList = taskService.getMyPublishTasks(userId, status);

            // 3. 返回成功
            return Result.success(taskList);

        } catch (Exception e) {
            logger.error("获取我的发布失败: {}", e.getMessage());
            return Result.error("token无效或已过期");
        }
    }

    // 接单接口
    @PostMapping("/takeTask")
    public Result takeTask(
            @RequestParam("taskId") Integer taskId,
            @RequestHeader("Authorization") String tokenHeader
    ) {
        // 分布式锁 key：每个任务独立锁
        String lockKey = "task:lock:" + taskId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试加锁：等待1秒，锁自动释放10秒
            boolean tryLock = lock.tryLock(1, 10, TimeUnit.SECONDS);
            if (!tryLock) {
                return Result.error("系统繁忙，请稍后再试");
            }

            // 1. 解析用户
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("userId");

            // 2. 查询任务
            Task task = taskService.getTaskById(taskId);
            if (task == null) {
                return Result.error("任务不存在");
            }

            // 3. 不能接自己的
            if (userId.equals(task.getUserId())) {
                return Result.error("不能接自己的任务");
            }

            // ==================== 乐观锁更新 ====================
            int rows = taskMapper.updateTaskStatusWhenReceive(taskId);
            if (rows == 0) {
                return Result.error("任务已被抢走或已结束");
            }

            // 4. 插入接单记录
            TaskAccept accept = new TaskAccept();
            accept.setTaskId(taskId.longValue());
            accept.setUserId(userId.longValue());
            accept.setStatus(0);
            accept.setCreateTime(LocalDateTime.now());
            taskAcceptService.save(accept);

            // ==================== 发通知给发布者 ====================
            String content = "你的任务「" + task.getTitle() + "」已被接单";
            Message message = new Message();
            message.setUserId(task.getUserId().longValue());
            message.setContent(content);
            message.setIsRead(0);
            message.setType(1);
            messageService.save(message);
            redisTemplate.opsForValue().increment("admin:unread:" + task.getUserId());
            // ========================================================

            logger.info("用户{} 接单成功 任务ID:{}", userId, taskId);
            return Result.success("接单成功");

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return Result.error("系统繁忙，请稍后再试");
        } catch (Exception e) {
            logger.error("接单异常 taskId:{}", taskId, e);
            return Result.error("操作失败");
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
    // 提交任务（仅接单人可见）
    @PostMapping("/submit")
    public Result submit(
            @RequestParam Integer taskId,
            @RequestHeader("Authorization") String tokenHeader
    ) {
        try {
            // 1. 解析 token（绝对安全）
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer loginUserId = (Integer) claims.get("userId");

            // 2. 查询任务
            Task task = taskService.getTaskById(taskId);
            if (task == null) {
                return Result.error("任务不存在");
            }

            // 3. 查询接单记录（正常查询，不捕获异常）
            TaskAccept accept = taskAcceptService.getByTaskIdAndUserId(taskId, loginUserId);

            // 4. 判断是否是接单人（正确写法）
            if (accept == null) {
                return Result.error("你不是该任务的接单人，无法提交");
            }

            // 5. 状态必须是 已接单(1)
            if (task.getStatus() == null) {
                return Result.error("任务状态异常");
            }
            if (!task.getStatus().equals(TaskStatus.ACCEPTED.getCode())) {
                return Result.error("只有已接单状态才能提交");
            }

            // 6. 更新为已完成
            task.setStatus(TaskStatus.COMPLETED.getCode());
            taskService.updateById(task);

            // 7. 任务完成积分+10
            Long acceptUserId = accept.getUserId();
            int addScore=10;
            //用户积分加10
            userService.addScore(acceptUserId,addScore);

            //写入积分流水
            ScoreLog scoreLog = new ScoreLog();
            scoreLog.setUserId(acceptUserId);
            scoreLog.setType(0);        // 0=收入
            scoreLog.setScore(addScore);
            scoreLog.setRemark("完成任务奖励积分");
            scoreLog.setCreateTime(LocalDateTime.now());
            scoreLogService.save(scoreLog); // 直接保存

            // ==================== 发通知给发布者 ====================
            String msgContent = "你的任务「" + task.getTitle() + "」已被完成";
            Message msg = new Message();
            msg.setUserId(task.getUserId().longValue());
            msg.setContent(msgContent);
            msg.setIsRead(0);
            msg.setType(1);
            messageService.save(msg);
            redisTemplate.opsForValue().increment("admin:unread:" + task.getUserId());
            // ========================================================

            return Result.success("提交成功，等待发布者确认,积分+10 马上到账");

        } catch (Exception e) {
            logger.error("提交任务失败：{}", e.getMessage() == null ? "空指针异常" : e.getMessage());
            e.printStackTrace(); // 控制台看真实错误
            return Result.error("提交失败，请重试");
        }
    }

    // 管理员-删除任务
    @DeleteMapping("/{taskId}")
    public Result deleteTask(@PathVariable Integer taskId,
                             @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足，仅管理员可删除");
            }
            taskService.deleteById(taskId);
            logger.info("管理员删除任务: taskId={}", taskId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败");
        }
    }

    // 收藏任务
    @PostMapping("/collect")
    public Result collect(@RequestBody Map<String, Integer> body,
                          @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("userId");
            Integer taskId = body.get("taskId");
            // 使用 Redis 存储收藏关系
            redisTemplate.opsForSet().add("user:collect:" + userId, String.valueOf(taskId));
            return Result.success("收藏成功");
        } catch (Exception e) {
            return Result.error("收藏失败");
        }
    }

    // 取消收藏
    @PostMapping("/uncollect")
    public Result uncollect(@RequestBody Map<String, Integer> body,
                            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("userId");
            Integer taskId = body.get("taskId");
            redisTemplate.opsForSet().remove("user:collect:" + userId, String.valueOf(taskId));
            return Result.success("已取消收藏");
        } catch (Exception e) {
            return Result.error("取消收藏失败");
        }
    }

    // 获取收藏列表
    @GetMapping("/collections")
    public Result collections(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userId = (Integer) claims.get("userId");
            java.util.Set<String> ids = redisTemplate.opsForSet().members("user:collect:" + userId);
            return Result.success(ids != null ? ids : java.util.Collections.emptySet());
        } catch (Exception e) {
            return Result.error("获取收藏失败");
        }
    }
}
