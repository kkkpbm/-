package com.mycity.task.controller;

import com.mycity.task.entity.*;
import com.mycity.task.mapper.ScoreGoodsMapper;
import com.mycity.task.mapper.ScoreOrderMapper;
import com.mycity.task.mapper.SignRecordMapper;
import com.mycity.task.service.MessageService;
import com.mycity.task.service.ScoreLogService;
import com.mycity.task.service.UserService;
import com.mycity.task.untils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/score")
public class ScoreLogController {

    private static final Logger logger = LoggerFactory.getLogger(ScoreLogController.class);

    @Autowired
    private ScoreLogService scoreLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private ScoreGoodsMapper scoreGoodsMapper;

    @Autowired
    private SignRecordMapper signRecordMapper;

    @Autowired
    private ScoreOrderMapper scoreOrderMapper;

    @Autowired
    private MessageService messageService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/log")
    public Result getScoreLog(@RequestParam Long userId) {
        return Result.success(scoreLogService.getScoreLog(userId));
    }

    @GetMapping("/my")
    public Result getMyScore(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("score", user.getScore() != null ? user.getScore() : 0);
            data.put("userId", userId);
            return Result.success(data);
        } catch (Exception e) {
            logger.error("获取积分失败: {}", e.getMessage());
            return Result.error("token无效或已过期");
        }
    }

    @PostMapping("/sign")
    public Result sign(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            LocalDate today = LocalDate.now();
            SignRecord existing = signRecordMapper.getByUserIdAndDate(userId, today);
            if (existing != null) {
                return Result.error("今日已签到");
            }

            SignRecord latest = signRecordMapper.getLatestByUserId(userId);
            int continuousDays = 1;
            if (latest != null && latest.getSignDate().plusDays(1).equals(today)) {
                continuousDays = latest.getContinuousDays() + 1;
            }

            int rewardScore = Math.min(continuousDays, 5);

            SignRecord record = new SignRecord();
            record.setUserId(userId);
            record.setSignDate(today);
            record.setContinuousDays(continuousDays);
            record.setRewardScore(rewardScore);
            record.setCreateTime(LocalDateTime.now());
            signRecordMapper.insert(record);

            userService.addScore(userId, rewardScore);

            ScoreLog scoreLog = new ScoreLog();
            scoreLog.setUserId(userId);
            scoreLog.setType(0);
            scoreLog.setScore(rewardScore);
            scoreLog.setRemark("签到奖励（连续" + continuousDays + "天）");
            scoreLog.setCreateTime(LocalDateTime.now());
            scoreLogService.save(scoreLog);

            Map<String, Object> data = new HashMap<>();
            data.put("rewardScore", rewardScore);
            data.put("continuousDays", continuousDays);

            logger.info("用户{} 签到成功，连续{}天，获得{}积分", userId, continuousDays, rewardScore);
            return Result.success(data);
        } catch (Exception e) {
            logger.error("签到失败: {}", e.getMessage());
            return Result.error("签到失败");
        }
    }

    @GetMapping("/sign/status")
    public Result getSignStatus(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            LocalDate today = LocalDate.now();
            SignRecord todayRecord = signRecordMapper.getByUserIdAndDate(userId, today);
            SignRecord latest = signRecordMapper.getLatestByUserId(userId);

            Map<String, Object> data = new HashMap<>();
            data.put("signedToday", todayRecord != null);
            data.put("continuousDays", latest != null ? latest.getContinuousDays() : 0);
            data.put("todayReward", todayRecord != null ? todayRecord.getRewardScore() : 0);

            return Result.success(data);
        } catch (Exception e) {
            logger.error("获取签到状态失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @GetMapping("/sign/records")
    public Result getSignRecords(@RequestHeader("Authorization") String tokenHeader,
                                  @RequestParam(defaultValue = "30") Integer limit) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            List<SignRecord> records = signRecordMapper.getListByUserId(userId, limit);
            return Result.success(records);
        } catch (Exception e) {
            logger.error("获取签到记录失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @PostMapping("/exchange")
    public Result exchangeScore(
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            Long goodsId = ((Number) request.get("goodsId")).longValue();

            ScoreGoods goods = scoreGoodsMapper.getById(goodsId);
            if (goods == null || goods.getStatus() == null || goods.getStatus() != 1) {
                return Result.error("商品不存在或已下架");
            }

            Integer consumeScore = goods.getPrice();
            String goodsName = goods.getName();

            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            int currentScore = user.getScore() != null ? user.getScore() : 0;
            if (currentScore < consumeScore) {
                return Result.error("积分不足");
            }

            userService.addScore(userId, -consumeScore);

            ScoreLog scoreLog = new ScoreLog();
            scoreLog.setUserId(userId);
            scoreLog.setType(1);
            scoreLog.setScore(-consumeScore);
            scoreLog.setRemark("兑换商品：" + goodsName);
            scoreLog.setCreateTime(LocalDateTime.now());
            scoreLogService.save(scoreLog);

            String orderNo = generateOrderNo();
            ScoreOrder order = new ScoreOrder();
            order.setOrderNo(orderNo);
            order.setUserId(userId);
            order.setGoodsId(goodsId);
            order.setGoodsName(goodsName);
            order.setScoreCost(consumeScore);
            order.setStatus(0);
            order.setCreateTime(LocalDateTime.now());
            scoreOrderMapper.insert(order);

            logger.info("用户{} 积分兑换成功，消耗{}积分，兑换商品：{}", userId, consumeScore, goodsName);

            // 发送通知给管理员
            String content = "用户兑换了积分商品：" + goodsName + "，订单号：" + orderNo;
            List<Long> adminIds = userService.findAllAdminIds();
            for (Long adminId : adminIds) {
                Message message = new Message();
                message.setUserId(adminId);
                message.setContent(content);
                message.setIsRead(0);
                message.setType(1);
                messageService.save(message);
                redisTemplate.opsForValue().increment("admin:unread:" + adminId);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("newScore", currentScore - consumeScore);
            data.put("goodsName", goodsName);
            data.put("orderNo", orderNo);
            return Result.success(data);

        } catch (Exception e) {
            logger.error("积分兑换失败: {}", e.getMessage());
            return Result.error("兑换失败，请重试");
        }
    }

    private String generateOrderNo() {
        return "SC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    @GetMapping("/orders")
    public Result getMyOrders(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            List<ScoreOrder> orders = scoreOrderMapper.getListByUserId(userId);
            return Result.success(orders);
        } catch (Exception e) {
            logger.error("获取兑换订单失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @GetMapping("/goods/list")
    public Result getGoodsList() {
        try {
            List<ScoreGoods> list = scoreGoodsMapper.listAll();
            return Result.success(list);
        } catch (Exception e) {
            logger.error("获取积分商品失败: {}", e.getMessage());
            return Result.error("获取商品失败");
        }
    }

    @PostMapping("/admin/add")
    public Result adminAddScore(
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足，仅管理员可操作");
            }

            Long userId = ((Number) request.get("userId")).longValue();
            Integer addScore = (Integer) request.get("score");
            String remark = (String) request.get("remark");

            if (addScore == null || addScore <= 0) {
                return Result.error("添加积分必须大于0");
            }

            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            userService.addScore(userId, addScore);

            ScoreLog scoreLog = new ScoreLog();
            scoreLog.setUserId(userId);
            scoreLog.setType(0);
            scoreLog.setScore(addScore);
            scoreLog.setRemark(remark != null ? remark : "管理员添加积分");
            scoreLog.setCreateTime(LocalDateTime.now());
            scoreLogService.save(scoreLog);

            logger.info("管理员为用户{} 添加{}积分", userId, addScore);
            return Result.success("积分添加成功");

        } catch (Exception e) {
            logger.error("管理员添加积分失败: {}", e.getMessage());
            return Result.error("操作失败");
        }
    }

    @GetMapping("/admin/orders")
    public Result adminGetOrders(@RequestHeader("Authorization") String tokenHeader,
                                  @RequestParam(required = false) Integer status) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            List<ScoreOrder> orders;
            if (status != null) {
                orders = scoreOrderMapper.getListByStatus(status);
            } else {
                orders = scoreOrderMapper.listAll();
            }
            return Result.success(orders);
        } catch (Exception e) {
            logger.error("获取兑换订单失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @PostMapping("/admin/order/{id}/finish")
    public Result adminFinishOrder(@PathVariable Long id,
                                    @RequestBody(required = false) Map<String, Object> request,
                                    @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            ScoreOrder order = scoreOrderMapper.getById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            if (order.getStatus() != 0) {
                return Result.error("只能完成待领取的订单");
            }

            String adminRemark = request != null ? (String) request.get("adminRemark") : null;
            scoreOrderMapper.updateStatus(id, 1, adminRemark);

            // 发送通知给用户
            Message userMsg = new Message();
            userMsg.setUserId(order.getUserId());
            userMsg.setContent("您的积分兑换订单「" + order.getGoodsName() + "」已完成，请前往领取商品");
            userMsg.setIsRead(0);
            userMsg.setType(1);
            messageService.save(userMsg);

            logger.info("管理员完成兑换订单 {}", id);
            return Result.success("订单已完成");
        } catch (Exception e) {
            logger.error("完成订单失败: {}", e.getMessage());
            return Result.error("操作失败");
        }
    }

    @PostMapping("/order/{id}/cancel")
    public Result cancelOrder(@PathVariable Long id,
                              @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer userIdInt = (Integer) claims.get("userId");
            Long userId = userIdInt != null ? userIdInt.longValue() : null;

            ScoreOrder order = scoreOrderMapper.getById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            if (!order.getUserId().equals(userId)) {
                return Result.error("无权操作此订单");
            }
            if (order.getStatus() != 0) {
                return Result.error("只能取消待领取的订单");
            }

            int updated = scoreOrderMapper.cancelOrder(id, userId, 2);
            if (updated == 0) {
                return Result.error("取消失败，请重试");
            }

            userService.addScore(userId, order.getScoreCost());

            ScoreLog scoreLog = new ScoreLog();
            scoreLog.setUserId(userId);
            scoreLog.setType(0);
            scoreLog.setScore(order.getScoreCost());
            scoreLog.setRemark("取消兑换订单，退还积分：" + order.getGoodsName());
            scoreLog.setCreateTime(LocalDateTime.now());
            scoreLogService.save(scoreLog);

            logger.info("用户{} 取消兑换订单{}，退还{}积分", userId, id, order.getScoreCost());
            return Result.success("订单已取消，积分已退还");
        } catch (Exception e) {
            logger.error("取消订单失败: {}", e.getMessage());
            return Result.error("操作失败");
        }
    }

    @PostMapping("/admin/order/{id}/reject")
    public Result adminRejectOrder(@PathVariable Long id,
                                   @RequestBody(required = false) Map<String, Object> request,
                                   @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            ScoreOrder order = scoreOrderMapper.getById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            if (order.getStatus() != 0) {
                return Result.error("只能拒绝待领取的订单");
            }

            String adminRemark = request != null ? (String) request.get("adminRemark") : "管理员拒绝";
            scoreOrderMapper.updateStatus(id, 2, adminRemark);

            userService.addScore(order.getUserId(), order.getScoreCost());

            ScoreLog scoreLog = new ScoreLog();
            scoreLog.setUserId(order.getUserId());
            scoreLog.setType(0);
            scoreLog.setScore(order.getScoreCost());
            scoreLog.setRemark("兑换被拒绝，退还积分：" + order.getGoodsName());
            scoreLog.setCreateTime(LocalDateTime.now());
            scoreLogService.save(scoreLog);

            // 发送通知给用户
            Message userMsg = new Message();
            userMsg.setUserId(order.getUserId());
            userMsg.setContent("您的积分兑换订单「" + order.getGoodsName() + "」已被拒绝，原因：" + adminRemark + "，积分已退还");
            userMsg.setIsRead(0);
            userMsg.setType(1);
            messageService.save(userMsg);

            logger.info("管理员拒绝兑换订单{}，退还用户{}积分{}", id, order.getUserId(), order.getScoreCost());
            return Result.success("订单已拒绝，积分已退还");
        } catch (Exception e) {
            logger.error("拒绝订单失败: {}", e.getMessage());
            return Result.error("操作失败");
        }
    }

    @GetMapping("/admin/goods/list")
    public Result adminGetGoodsList(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            List<ScoreGoods> list = scoreGoodsMapper.listAllForAdmin();
            return Result.success(list);
        } catch (Exception e) {
            logger.error("获取积分商品失败: {}", e.getMessage());
            return Result.error("获取失败");
        }
    }

    @PostMapping("/admin/goods/add")
    public Result adminAddGoods(@RequestBody ScoreGoods goods,
                                @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            if (goods.getName() == null || goods.getName().trim().isEmpty()) {
                return Result.error("商品名称不能为空");
            }
            if (goods.getPrice() == null || goods.getPrice() <= 0) {
                return Result.error("积分价格必须大于0");
            }

            if (goods.getIcon() == null || goods.getIcon().trim().isEmpty()) {
                goods.setIcon("🎁");
            }
            if (goods.getStock() == null) {
                goods.setStock(-1);
            }
            if (goods.getStatus() == null) {
                goods.setStatus(1);
            }
            goods.setCreateTime(LocalDateTime.now());

            scoreGoodsMapper.insert(goods);
            logger.info("管理员添加积分商品：{}", goods.getName());
            return Result.success(goods);
        } catch (Exception e) {
            logger.error("添加商品失败: {}", e.getMessage());
            return Result.error("添加失败");
        }
    }

    @PostMapping("/admin/goods/update")
    public Result adminUpdateGoods(@RequestBody ScoreGoods goods,
                                   @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            if (goods.getId() == null) {
                return Result.error("商品ID不能为空");
            }

            ScoreGoods existing = scoreGoodsMapper.getById(goods.getId());
            if (existing == null) {
                return Result.error("商品不存在");
            }

            scoreGoodsMapper.update(goods);
            logger.info("管理员更新积分商品：{}", goods.getId());
            return Result.success("更新成功");
        } catch (Exception e) {
            logger.error("更新商品失败: {}", e.getMessage());
            return Result.error("更新失败");
        }
    }

    @PostMapping("/admin/goods/{id}/status")
    public Result adminUpdateGoodsStatus(@PathVariable Long id,
                                         @RequestBody Map<String, Integer> request,
                                         @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            Integer status = request.get("status");
            if (status == null || (status != 0 && status != 1)) {
                return Result.error("状态值无效");
            }

            scoreGoodsMapper.updateStatus(id, status);
            logger.info("管理员{}积分商品：{}", status == 1 ? "上架" : "下架", id);
            return Result.success(status == 1 ? "上架成功" : "下架成功");
        } catch (Exception e) {
            logger.error("更新商品状态失败: {}", e.getMessage());
            return Result.error("操作失败");
        }
    }

    @DeleteMapping("/admin/goods/{id}")
    public Result adminDeleteGoods(@PathVariable Long id,
                                   @RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(token);
            Integer role = (Integer) claims.get("role");
            if (role == null || role != 1) {
                return Result.error("权限不足");
            }

            scoreGoodsMapper.deleteById(id);
            logger.info("管理员删除积分商品：{}", id);
            return Result.success("删除成功");
        } catch (Exception e) {
            logger.error("删除商品失败: {}", e.getMessage());
            return Result.error("删除失败");
        }
    }
}